package com.thinker.poweramp.v3.skins.ics;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class SkinInfoActivity extends Activity {

    private static final int ACCENT = 0xFF33B5E5;
    private static final String POWERAMP_PACKAGE = "com.maxmpz.audioplayer";
    private static final String PREFS_NAME = "skin_prefs";
    private static final String KEY_LAST_SKIN = "last_skin";
    private static final String SKIN_BLUE = "ICS_Blue";
    private static final String SKIN_PURPLE = "ICS_Purple";
    private static final String SKIN_GREEN = "ICS_Green";
    private static final String SKIN_ORANGE = "ICS_Orange";
    private static final String SKIN_WHITE = "ICS_White";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final int pad = dp(24);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.BLACK);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, pad, pad, pad);
        scrollView.addView(content);

        TextView title = new TextView(this);
        title.setText("ICS Skins for Poweramp");
        title.setTextColor(ACCENT);
        title.setTextSize(26);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Tap a skin to start Poweramp with it applied.");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(15);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(8);
        subtitleParams.bottomMargin = dp(20);
        content.addView(subtitle, subtitleParams);

        addSkinButton(content, "ICS Blue", SKIN_BLUE, R.style.ICS_Blue);
        addSkinButton(content, "ICS Purple", SKIN_PURPLE, R.style.ICS_Purple);
        addSkinButton(content, "ICS Green", SKIN_GREEN, R.style.ICS_Green);
        addSkinButton(content, "ICS Orange", SKIN_ORANGE, R.style.ICS_Orange);
        addSkinButton(content, "ICS White", SKIN_WHITE, R.style.ICS_White);

        Button settingsButton = makeButton("Open Poweramp Theme Settings");
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        settingsParams.topMargin = dp(20);
        settingsButton.setOnClickListener(v -> openThemeSettings());
        content.addView(settingsButton, settingsParams);

        scrollView.setOnApplyWindowInsetsListener((v, insets) -> {
            int left;
            int top;
            int right;
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                left = bars.left;
                top = bars.top;
                right = bars.right;
                bottom = bars.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            content.setPadding(pad + left, pad + top, pad + right, pad + bottom);
            return insets;
        });

        setContentView(scrollView);
        scrollView.requestApplyInsets();
    }

    private void addSkinButton(LinearLayout parent, String label, String skinKey, int styleRes) {
        Button button = makeButton(label);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        button.setOnClickListener(v -> applySkin(styleRes, skinKey));
        parent.addView(button, params);
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setAllCaps(false);

        Drawable normal = skinDrawable(0xFF1F1F1F, 1);
        Drawable focused = skinDrawable(0xFF333333, 2);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused}, focused);
        states.addState(new int[0], normal);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(4));
        RippleDrawable ripple = new RippleDrawable(
                ColorStateList.valueOf(0x6633B5E5), states, mask);
        button.setBackground(ripple);
        return button;
    }

    private Drawable skinDrawable(int fillColor, int strokeWidthDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(4));
        drawable.setStroke(dp(strokeWidthDp), ACCENT);
        return drawable;
    }

    private String findPowerampPackage() {
        PackageManager pm = getPackageManager();
        try {
            pm.getPackageInfo(POWERAMP_PACKAGE, 0);
            return POWERAMP_PACKAGE;
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        ResolveInfo info = pm.resolveService(
                new Intent("com.maxmpz.audioplayer.API_COMMAND"), 0);
        if (info != null && info.serviceInfo != null
                && info.serviceInfo.packageName != null
                && !info.serviceInfo.packageName.isEmpty()) {
            return info.serviceInfo.packageName;
        }
        return null;
    }

    private void applySkin(int styleRes, String skinKey) {
        String pak = findPowerampPackage();
        if (pak == null) {
            showNotInstalled();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .setClassName(pak, "com.maxmpz.audioplayer.StartupActivity")
                .putExtra("theme_pak", getPackageName())
                .putExtra("theme_id", styleRes);
        try {
            startActivity(intent);
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit().putString(KEY_LAST_SKIN, skinKey).apply();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to start Poweramp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private int lastSkinStyleRes() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String key = prefs.getString(KEY_LAST_SKIN, SKIN_BLUE);
        if (key == null) {
            return R.style.ICS_Blue;
        }
        switch (key) {
            case SKIN_PURPLE:
                return R.style.ICS_Purple;
            case SKIN_GREEN:
                return R.style.ICS_Green;
            case SKIN_ORANGE:
                return R.style.ICS_Orange;
            case SKIN_WHITE:
                return R.style.ICS_White;
            default:
                return R.style.ICS_Blue;
        }
    }

    private void openThemeSettings() {
        String pak = findPowerampPackage();
        if (pak == null) {
            showNotInstalled();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .setClassName(pak, "com.maxmpz.audioplayer.SettingsActivity")
                .putExtra("open", "theme")
                .putExtra("theme_pak", getPackageName())
                .putExtra("theme_id", lastSkinStyleRes());
        try {
            startActivityForResult(intent, 1);
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to open Poweramp settings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showNotInstalled() {
        Toast.makeText(this, "Poweramp is not installed", Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
