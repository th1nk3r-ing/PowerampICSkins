#!/usr/bin/env python3
"""Dump and summarize color resources from the old Poweramp ICS skin APKs."""
import glob
import os
import re
import subprocess
import sys

DEFAULT_APKS = sorted(glob.glob("reference/apks/PowerampSkin-ICS-*.apk"))
AAPT2_CANDIDATES = [
    os.path.expanduser("~/Library/Android/sdk/build-tools/36.0.0/aapt2"),
]

RES_RE = re.compile(r"^\s*resource 0x[0-9a-fA-F]+ color/(\S+)(?:\s+PUBLIC)?\s*$")
VAL_RE = re.compile(r"^\s*\(\)\s+#([0-9a-fA-F]+)\s*$")
PKG_RE = re.compile(r"^package: name='([^']+)'.*versionName='([^']+)'")


def find_aapt2():
    for path in AAPT2_CANDIDATES:
        if os.path.isfile(path) and os.access(path, os.X_OK):
            return path
    sdk = os.path.expanduser("~/Library/Android/sdk/build-tools")
    found = sorted(glob.glob(os.path.join(sdk, "*", "aapt2")))
    if found:
        return found[-1]
    sys.exit("aapt2 not found (expected under ~/Library/Android/sdk/build-tools/36.0.0)")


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


def dump_colors(aapt2, apk):
    pkg = ""
    badging = subprocess.run(
        [aapt2, "dump", "badging", apk],
        capture_output=True, text=True, check=True,
    ).stdout
    for line in badging.splitlines():
        m = PKG_RE.match(line)
        if m:
            pkg = f"{m.group(1)} v{m.group(2)}"
            break

    colors = []
    out = subprocess.run(
        [aapt2, "dump", "resources", apk],
        capture_output=True, text=True, check=True,
    ).stdout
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
    return pkg, colors


def main():
    aapt2 = find_aapt2()
    apks = sys.argv[1:] or DEFAULT_APKS
    if not apks:
        sys.exit("no PowerampSkin-ICS-*.apk files found under reference/apks")

    accents = []
    for apk in apks:
        pkg, colors = dump_colors(aapt2, apk)
        print(f"== {os.path.basename(apk)}  [{pkg}]")
        for name, value in colors:
            print(f"  {name:<24} {value}")
            if name == "matte_text_color_2":
                accents.append((os.path.basename(apk), value))
        if not colors:
            print("  (no inline color resources)")

    if accents:
        print("\n== Accent (color/matte_text_color_2)")
        for apk_name, value in accents:
            print(f"  {apk_name:<36} {value}")


if __name__ == "__main__":
    main()
