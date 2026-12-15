package com.thinker.poweramp.v3.skins.ics;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class SkinInfoActivity extends Activity {

    private static final int ACCENT = 0xFF33B5E5;
    private static final String POWERAMP_PACKAGE = "com.maxmpz.audioplayer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = dp(24);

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

        addSkinButton(content, "ICS Blue", R.style.ICS_Blue);
        addSkinButton(content, "ICS Purple", R.style.ICS_Purple);
        addSkinButton(content, "ICS Green", R.style.ICS_Green);
        addSkinButton(content, "ICS Orange", R.style.ICS_Orange);
        addSkinButton(content, "ICS White", R.style.ICS_White);

        Button settingsButton = makeButton("Open Poweramp Theme Settings");
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        settingsParams.topMargin = dp(20);
        settingsButton.setOnClickListener(v -> openThemeSettings());
        content.addView(settingsButton, settingsParams);

        setContentView(scrollView);
    }

    private void addSkinButton(LinearLayout parent, String label, int styleRes) {
        Button button = makeButton(label);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        button.setOnClickListener(v -> applySkin(styleRes));
        parent.addView(button, params);
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1F1F1F);
        bg.setCornerRadius(dp(4));
        bg.setStroke(dp(1), ACCENT);
        button.setBackground(bg);
        return button;
    }

    private String findPowerampPackage() {
        PackageManager pm = getPackageManager();
        try {
            pm.getPackageInfo(POWERAMP_PACKAGE, 0);
            return POWERAMP_PACKAGE;
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        List<ResolveInfo> matches = pm.queryIntentActivities(
                new Intent("com.maxmpz.audioplayer.API_COMMAND"), 0);
        if (matches != null && !matches.isEmpty()) {
            return matches.get(0).activityInfo.packageName;
        }
        return null;
    }

    private void applySkin(int styleRes) {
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
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to start Poweramp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
                .putExtra("theme_id", R.style.ICS_Blue);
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
