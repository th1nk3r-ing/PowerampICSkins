#!/usr/bin/env python3
"""Dump and summarize color resources from the old Poweramp ICS skin APKs."""
import argparse
import glob
import os
import re
import shutil
import subprocess
import sys

APK_PATTERN = "PowerampSkin-ICS-*.apk"
REPO_APK_DIR = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "reference", "apks"
)

RES_RE = re.compile(r"^\s*resource 0x[0-9a-fA-F]+ color/(\S+)(?:\s+PUBLIC)?\s*$")
VAL_RE = re.compile(r"^\s*\(\)\s+#([0-9a-fA-F]+)\s*$")
PKG_RE = re.compile(r"^package: name='([^']+)'")
VERSION_CODE_RE = re.compile(r"versionCode='([^']*)'")
VERSION_NAME_RE = re.compile(r"versionName='([^']*)'")


def build_tools_version_key(path):
    version = os.path.basename(os.path.dirname(path))
    parts = tuple(int(part) for part in re.findall(r"\d+", version))
    return parts or (0,)


def find_aapt2(explicit):
    checked = []

    def executable(path):
        return os.path.isfile(path) and os.access(path, os.X_OK)

    if explicit:
        checked.append(f"--aapt2: {explicit}")
        if executable(explicit):
            return explicit
        sys.exit("aapt2 not executable: %s (from --aapt2)" % explicit)

    env_aapt2 = os.environ.get("AAPT2")
    if env_aapt2:
        env_path = os.path.expanduser(env_aapt2)
        checked.append(f"AAPT2: {env_path}")
        if executable(env_path):
            return env_path

    checked.append("PATH: aapt2")
    path_aapt2 = shutil.which("aapt2")
    if path_aapt2:
        return path_aapt2

    sdk_roots = []
    seen_roots = set()
    for source, value in (
        ("ANDROID_HOME", os.environ.get("ANDROID_HOME")),
        ("ANDROID_SDK_ROOT", os.environ.get("ANDROID_SDK_ROOT")),
        ("macOS SDK", os.path.expanduser("~/Library/Android/sdk")),
        ("Linux SDK", os.path.expanduser("~/Android/Sdk")),
    ):
        if not value:
            continue
        root = os.path.abspath(os.path.expanduser(value))
        if root in seen_roots:
            continue
        seen_roots.add(root)
        sdk_roots.append((source, root))

    for source, root in sdk_roots:
        build_tools = os.path.join(root, "build-tools")
        candidates = glob.glob(os.path.join(build_tools, "*", "aapt2"))
        candidates.sort(key=build_tools_version_key, reverse=True)
        for candidate in candidates:
            checked.append(f"{source}: {candidate}")
            if executable(candidate):
                return candidate
        if not candidates:
            checked.append(f"{source}: {build_tools}/*/aapt2")

    sys.exit("aapt2 not found. Searched:\n" + "\n".join("  " + item for item in checked))


def normalize_hex(raw):
    h = raw.lower()
    if len(h) == 3:
        h = "ff" + "".join(c * 2 for c in h)
    elif len(h) == 4:
        h = "".join(c * 2 for c in h)
    elif len(h) == 6:
        h = "ff" + h
    if len(h) != 8:
        return "#" + raw.lower()
    if h.startswith("ff"):
        return "#" + h[2:]
    return "#" + h


def run_aapt2(aapt2, *args):
    result = subprocess.run(
        [aapt2, *args],
        capture_output=True,
        text=True,
    )
    if result.returncode != 0:
        lines = (result.stderr or result.stdout).strip().splitlines()
        detail = lines[-1] if lines else f"exit status {result.returncode}"
        raise RuntimeError(detail)
    return result.stdout


def parse_badging(aapt2, apk):
    badging = run_aapt2(aapt2, "dump", "badging", apk)
    for line in badging.splitlines():
        m = PKG_RE.match(line)
        if not m:
            continue
        version_code_match = VERSION_CODE_RE.search(line)
        version_name_match = VERSION_NAME_RE.search(line)
        raw_code = version_code_match.group(1) if version_code_match else ""
        try:
            version_code = int(raw_code)
        except ValueError:
            version_code = -1
        version_name = version_name_match.group(1) if version_name_match else ""
        return m.group(1), version_code, version_name
    raise ValueError("package metadata not found in badging output")


def dump_colors(aapt2, apk):
    out = run_aapt2(aapt2, "dump", "resources", apk)
    colors = []
    current = None
    for line in out.splitlines():
        m = RES_RE.match(line)
        if m:
            current = m.group(1)
            continue
        if current:
            v = VAL_RE.match(line)
            if v:
                colors.append((current, normalize_hex(v.group(1))))
            current = None
    return colors


def expand_apk_args(patterns):
    apks = []
    for pattern in patterns:
        matches = sorted(glob.glob(pattern))
        if not matches:
            if glob.has_magic(pattern):
                sys.exit(f"no APKs matched pattern: {pattern}")
            sys.exit(f"APK not found: {pattern}")
        for path in matches:
            if path not in apks:
                apks.append(path)
    return apks


def find_default_apks(apk_dir):
    if apk_dir:
        search = [(os.path.expanduser(apk_dir), "--apk-dir")]
    else:
        env_dir = os.environ.get("POWERAMP_SKIN_APK_DIR")
        if env_dir:
            search = [(os.path.expanduser(env_dir), "POWERAMP_SKIN_APK_DIR")]
        else:
            search = [
                (REPO_APK_DIR, "repository reference/apks"),
                (os.getcwd(), "current directory"),
            ]

    searched = []
    for directory, source in search:
        directory = os.path.abspath(directory)
        pattern = os.path.join(directory, APK_PATTERN)
        searched.append(f"{directory} ({source})")
        matches = sorted(glob.glob(pattern))
        if matches:
            return matches
    sys.exit(
        f"no {APK_PATTERN} files found (searched: {', '.join(searched)}); "
        "pass APK paths/glob explicitly or use --apk-dir / POWERAMP_SKIN_APK_DIR"
    )


def select_records(records, all_versions):
    if all_versions:
        return records

    best = {}
    order = []
    for record in records:
        pkg = record["package"]
        current = best.get(pkg)
        if current is None:
            best[pkg] = record
            order.append(pkg)
            continue
        if record["version_code"] > current["version_code"]:
            print(
                f"note: {pkg}: choosing {record['apk']} "
                f"(versionCode {record['version_code']}) over {current['apk']} "
                f"(versionCode {current['version_code']})",
                file=sys.stderr,
            )
            best[pkg] = record
        elif record["version_code"] < current["version_code"]:
            print(
                f"note: {pkg}: skipping {record['apk']} "
                f"(versionCode {record['version_code']}); using {current['apk']} "
                f"(versionCode {current['version_code']})",
                file=sys.stderr,
            )
        else:
            print(
                f"note: {pkg}: duplicate versionCode {record['version_code']}; "
                f"skipping {record['apk']} (using {current['apk']})",
                file=sys.stderr,
            )
    return [best[pkg] for pkg in order]


def main():
    parser = argparse.ArgumentParser(
        description="Dump and summarize color resources from old Poweramp ICS skin APKs.",
    )
    parser.add_argument(
        "apks",
        nargs="*",
        help="APK paths or glob patterns (expanded by this script); "
        "defaults to PowerampSkin-ICS-*.apk",
    )
    parser.add_argument(
        "--apk-dir",
        help="directory to search for PowerampSkin-ICS-*.apk when no APKs are given "
        "(overrides POWERAMP_SKIN_APK_DIR; falls back to reference/apks and current dir)",
    )
    parser.add_argument(
        "--aapt2",
        help="path to aapt2 executable (overrides AAPT2 env, PATH, ANDROID_HOME, ANDROID_SDK_ROOT)",
    )
    parser.add_argument(
        "--all-versions",
        action="store_true",
        help="process every APK even if multiple versions of the same package are given "
        "(default: keep only the highest versionCode per package)",
    )
    args = parser.parse_args()

    aapt2 = find_aapt2(args.aapt2)
    if args.apks:
        apks = expand_apk_args(args.apks)
    else:
        apks = find_default_apks(args.apk_dir)

    failed = False
    records = []
    for apk in apks:
        try:
            package, version_code, version_name = parse_badging(aapt2, apk)
        except (OSError, subprocess.SubprocessError, RuntimeError, ValueError) as exc:
            print(f"error: {apk}: {exc}", file=sys.stderr)
            failed = True
            continue
        records.append(
            {
                "apk": apk,
                "package": package,
                "version_code": version_code,
                "version_name": version_name,
            }
        )

    accents = []
    for record in select_records(records, args.all_versions):
        apk = record["apk"]
        try:
            colors = dump_colors(aapt2, apk)
        except (OSError, subprocess.SubprocessError, RuntimeError) as exc:
            print(f"error: {apk}: {exc}", file=sys.stderr)
            failed = True
            continue
        pkg = f"{record['package']} v{record['version_name']}"
        print(f"== {os.path.basename(apk)}  [{pkg}]")
        for name, value in colors:
            print(f"  {name:<24} {value}")
            if name == "matte_text_color_2":
                accents.append((os.path.basename(apk), value))
        if not colors:
            print("  (no default-config inline colors)")

    if accents:
        print("\n== Accent (color/matte_text_color_2)")
        for apk_name, value in accents:
            print(f"  {apk_name:<36} {value}")

    if failed:
        sys.exit(1)


if __name__ == "__main__":
    main()
