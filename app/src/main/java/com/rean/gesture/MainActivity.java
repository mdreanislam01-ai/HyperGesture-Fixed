package com.rean.gesture;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * HyperGesture Fixed — normal polished app UI.
 * Header with logo + title + three-dot menu, Bangla/English toggle
 * (persisted), setup steps and status. Original code.
 */
public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private boolean bn; // true = Bangla, false = English
    private TextView statusView;

    private static final int PLUM = Color.parseColor("#2e0a3e");
    private static final int PURPLE = Color.parseColor("#7c2d8e");
    private static final int ROSE = Color.parseColor("#e2548a");
    private static final int BG = Color.parseColor("#faf5fc");
    private static final int CARD = Color.WHITE;
    private static final int MUTED = Color.parseColor("#6b5b73");

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("hgf", MODE_PRIVATE);
        bn = prefs.getBoolean("bn", true);
        buildUi();
    }

    @Override protected void onResume() {
        super.onResume();
        if (statusView != null) statusView.setText(statusText());
    }

    private String t(String bangla, String english) { return bn ? bangla : english; }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private void buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BG);

        page.addView(header());

        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(16), dp(18), dp(28));
        sv.addView(root);
        page.addView(sv, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Status card
        LinearLayout statusCard = card();
        TextView statusTitle = text(t("অবস্থা", "Status"), 15, PLUM, true);
        statusView = text(statusText(), 15, MUTED, false);
        statusView.setPadding(0, dp(6), 0, 0);
        statusCard.addView(statusTitle);
        statusCard.addView(statusView);
        root.addView(statusCard);

        // How it works card
        LinearLayout howCard = card();
        howCard.addView(text(t("কীভাবে কাজ করে", "How it works"), 17, PLUM, true));
        howCard.addView(body(t(
            "HyperOS-এ থার্ড-পার্টি লঞ্চারেও জেসচার নেভিগেশন।\n\n"
            + "• বাম/ডান পাশ থেকে টানুন → Back\n"
            + "• নিচ থেকে উপরে টানুন → Home\n"
            + "• নিচ থেকে টেনে ধরে রাখুন → Recent apps",
            "Gesture navigation on HyperOS, even with a third-party launcher.\n\n"
            + "• Swipe in from the left/right edge → Back\n"
            + "• Swipe up from the bottom → Home\n"
            + "• Swipe up and hold → Recent apps")));
        root.addView(howCard);

        // Setup card
        LinearLayout setupCard = card();
        setupCard.addView(text(t("সেটআপের ধাপ", "Setup steps"), 17, PLUM, true));
        setupCard.addView(body(t(
            "নিচের বাটনগুলো ০ থেকে ৬ পর্যন্ত একে একে চাপুন:\n"
            + "০) অ্যাপ সেটিংসে ⋮ মেনু থেকে Allow restricted settings দিন\n"
            + "১) Accessibility-তে HyperGesture Fixed চালু করুন\n"
            + "২) Overlay অনুমতি দিন\n"
            + "৩) পছন্দের লঞ্চারটি ডিফল্ট করুন\n"
            + "৪) নেভিগেশন সেটিংসে Gestures বেছে ৩-বাটন বার লুকান\n"
            + "৫) Autostart চালু করুন, ৬) ব্যাটারি সাশ্রয় বন্ধ করুন\n\n"
            + "নোট: ফোন রিস্টার্ট বা লঞ্চার বদলালে HyperOS বাটন বার ফিরিয়ে আনতে পারে — তখন ৪ নম্বর ধাপ আবার করুন।",
            "Tap the buttons below in order, 0 to 6:\n"
            + "0) In App settings, ⋮ menu → Allow restricted settings\n"
            + "1) Turn on HyperGesture Fixed in Accessibility\n"
            + "2) Allow display over other apps\n"
            + "3) Set your favourite launcher as default\n"
            + "4) In navigation settings choose Gestures to hide the 3-button bar\n"
            + "5) Turn on Autostart, 6) turn off battery saving\n\n"
            + "Note: after a restart or launcher change HyperOS may bring the button bar back — repeat step 4.")));
        root.addView(setupCard);

        root.addView(btn(t("০) অ্যাপ সেটিংস — Allow restricted settings দিন", "0) App settings — Allow restricted settings"), false, v -> openAppInfo()));
        root.addView(btn(t("১) Accessibility চালু করুন", "1) Turn on Accessibility"), true, v -> openAccessibility()));
        root.addView(btn(t("২) অন্য অ্যাপের উপরে দেখানোর অনুমতি (Overlay)", "2) Display over other apps (Overlay)"), false, v -> openOverlay()));
        root.addView(btn(t("৩) ডিফল্ট লঞ্চার বেছে নিন", "3) Choose default launcher"), false, v -> openDefaultLauncher()));
        root.addView(btn(t("৪) নেভিগেশন সেটিংস (বাটন লুকান)", "4) Navigation settings (hide buttons)"), false, v -> openNavigation()));
        root.addView(btn(t("৫) Autostart চালু করুন (HyperOS)", "5) Turn on Autostart (HyperOS)"), false, v -> openAutostart()));
        root.addView(btn(t("৬) ব্যাটারি সাশ্রয় বন্ধ করুন", "6) Turn off battery saving for this app"), false, v -> openBattery()));

        // Language toggle row
        LinearLayout langRow = new LinearLayout(this);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langRow.setGravity(Gravity.CENTER);
        langRow.setPadding(0, dp(14), 0, 0);
        Button bnBtn = langBtn("বাংলা", bn);
        Button enBtn = langBtn("English", !bn);
        bnBtn.setOnClickListener(v -> setLang(true));
        enBtn.setOnClickListener(v -> setLang(false));
        langRow.addView(bnBtn);
        langRow.addView(enBtn);
        root.addView(langRow);

        TextView footer = text("HyperGesture Fixed • " + versionName(), 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);

        setContentView(page);
    }

    /** Header bar: logo, app name + tagline, three-dot menu. */
    private View header() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(16), dp(12), dp(8), dp(12));
        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT, new int[]{PLUM, PURPLE});
        bar.setBackground(bg);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
        logo.setLayoutParams(lp);
        bar.addView(logo);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(12), 0, 0, 0);
        TextView title = text("HyperGesture Fixed", 20, Color.WHITE, true);
        TextView tagline = text(t("HyperOS জেসচার নেভিগেশন", "Gesture navigation for HyperOS"),
            13, Color.parseColor("#e8d5f2"), false);
        titles.addView(title);
        titles.addView(tagline);
        bar.addView(titles, new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView dots = text("⋮", 26, Color.WHITE, true);
        dots.setGravity(Gravity.CENTER);
        dots.setPadding(dp(14), dp(6), dp(14), dp(6));
        dots.setOnClickListener(this::showMenu);
        bar.addView(dots);
        return bar;
    }

    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, bn ? "ভাষা: English" : "Language: বাংলা");
        menu.getMenu().add(0, 2, 1, t("সেটিংস", "Settings"));
        menu.getMenu().add(0, 3, 2, t("সম্পর্কে", "About"));
        menu.getMenu().add(0, 4, 3, t("সংস্করণ", "Version") + " " + versionName());
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: setLang(!bn); return true;
                case 2: openAppInfo(); return true;
                case 3: showAbout(); return true;
                case 4:
                    Toast.makeText(this, "HyperGesture Fixed " + versionName(),
                        Toast.LENGTH_SHORT).show();
                    return true;
                default: return false;
            }
        });
        menu.show();
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
            .setTitle(t("সম্পর্কে", "About"))
            .setMessage(t(
                "HyperGesture Fixed " + versionName() + "\n\n"
                + "HyperOS-এ থার্ড-পার্টি লঞ্চার ব্যবহার করলেও জেসচার নেভিগেশন ফিরিয়ে আনে। "
                + "পাশ থেকে টানলে Back, নিচ থেকে টানলে Home, টেনে ধরে রাখলে Recent। রুট লাগে না।\n\n"
                + "তৈরি: MD REAN ISLAM",
                "HyperGesture Fixed " + versionName() + "\n\n"
                + "Brings gesture navigation back on HyperOS with any third-party launcher. "
                + "Swipe from the side for Back, from the bottom for Home, swipe and hold for Recents. No root needed.\n\n"
                + "Made by MD REAN ISLAM"))
            .setPositiveButton(t("ঠিক আছে", "OK"), null)
            .show();
    }

    private void setLang(boolean bangla) {
        bn = bangla;
        prefs.edit().putBoolean("bn", bn).apply();
        buildUi();
    }

    private String versionName() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return "v" + pi.versionName;
        } catch (Exception e) { return ""; }
    }

    private boolean serviceEnabled() {
        String enabled = Settings.Secure.getString(getContentResolver(),
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (TextUtils.isEmpty(enabled)) return false;
        return enabled.toLowerCase().contains(getPackageName().toLowerCase());
    }

    private String mark(boolean ok) { return ok ? "✅ " : "⚠️ "; }

    private boolean overlayOk() {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
    }

    private boolean batteryOk() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        } catch (Exception e) { return false; }
    }

    private String statusText() {
        return mark(serviceEnabled()) + t("জেসচার সার্ভিস (Accessibility)", "Gesture service (Accessibility)")
            + "\n" + mark(overlayOk()) + t("Overlay অনুমতি", "Overlay permission")
            + "\n" + mark(batteryOk()) + t("ব্যাটারি সাশ্রয় বন্ধ", "Battery saving off")
            + (serviceEnabled() ? "" : "\n" + t("সার্ভিস বন্ধ — ০ ও ১ নম্বর বাটন চাপুন", "Service is OFF — tap buttons 0 and 1"));
    }

    // ---- Settings openers: try several known addresses, never crash ----
    private boolean tryOpen(Intent i) {
        try {
            if (i.resolveActivity(getPackageManager()) == null) return false;
            startActivity(i);
            return true;
        } catch (Exception e) { return false; }
    }

    private void openFirst(String manualHint, Intent... candidates) {
        for (Intent i : candidates) if (tryOpen(i)) return;
        Toast.makeText(this, manualHint, Toast.LENGTH_LONG).show();
        tryOpen(new Intent(Settings.ACTION_SETTINGS));
    }

    private Intent comp(String pkg, String cls) {
        Intent i = new Intent();
        i.setComponent(new ComponentName(pkg, cls));
        return i;
    }

    private void openAppInfo() {
        Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        details.setData(Uri.parse("package:" + getPackageName()));
        openFirst(t("Settings → Apps → HyperGesture Fixed খুলুন", "Open Settings → Apps → HyperGesture Fixed"),
            details,
            new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS),
            new Intent(Settings.ACTION_APPLICATION_SETTINGS));
    }

    private void openAccessibility() {
        String svc = getPackageName() + "/" + getPackageName() + ".GestureService";
        Intent main = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        Bundle args = new Bundle();
        args.putString(":settings:fragment_args_key", svc);
        main.putExtra(":settings:show_fragment_args", args);
        main.putExtra(":settings:fragment_args_key", svc);
        openFirst(t("Settings → Accessibility → HyperGesture Fixed চালু করুন", "Settings → Accessibility → turn on HyperGesture Fixed"),
            main,
            comp("com.android.settings", "com.android.settings.Settings$AccessibilitySettingsActivity"),
            new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
    }

    private void openOverlay() {
        if (overlayOk()) {
            Toast.makeText(this, t("Overlay অনুমতি আগেই দেওয়া আছে ✅", "Overlay permission already given ✅"), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent withPkg = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:" + getPackageName()));
        openFirst(t("Settings → Apps → Special access → Display over other apps", "Settings → Apps → Special access → Display over other apps"),
            withPkg, new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
    }

    private void openDefaultLauncher() {
        openFirst(t("Settings → Apps → Default apps → Home app", "Settings → Apps → Default apps → Home app"),
            new Intent(Settings.ACTION_HOME_SETTINGS),
            new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            comp("com.android.settings", "com.android.settings.Settings$HomeSettingsActivity"));
    }

    private void openNavigation() {
        openFirst(t("Settings → Home screen → System navigation → Gestures", "Settings → Home screen → System navigation → Gestures"),
            comp("com.android.settings", "com.android.settings.Settings$FullScreenDisplaySettingsActivity"),
            new Intent("android.settings.NAVIGATION_SETTINGS"),
            comp("com.android.settings", "com.android.settings.Settings$HomeScreenSettingsActivity"),
            new Intent(Settings.ACTION_DISPLAY_SETTINGS));
    }

    private void openAutostart() {
        Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        details.setData(Uri.parse("package:" + getPackageName()));
        openFirst(t("Settings → Apps → HyperGesture Fixed → Autostart চালু করুন", "Settings → Apps → HyperGesture Fixed → turn on Autostart"),
            comp("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
            details);
    }

    private void openBattery() {
        if (batteryOk()) {
            Toast.makeText(this, t("ব্যাটারি সাশ্রয় আগেই বন্ধ আছে ✅", "Battery saving already off ✅"), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent req = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:" + getPackageName()));
        openFirst(t("Settings → Apps → HyperGesture Fixed → Battery → No restrictions", "Settings → Apps → HyperGesture Fixed → Battery → No restrictions"),
            req, new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(rounded(CARD, 16));
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setElevation(dp(2));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 0, 0, dp(14));
        c.setLayoutParams(p);
        return c;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private TextView body(String s) {
        TextView tv = text(s, 15, Color.parseColor("#3a2b42"), false);
        tv.setLineSpacing(0, 1.25f);
        tv.setPadding(0, dp(8), 0, 0);
        return tv;
    }

    private Button btn(String label, boolean primary, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(primary ? Color.WHITE : PLUM);
        b.setBackground(rounded(primary ? PURPLE : Color.parseColor("#f0e2f7"), 14));
        b.setPadding(dp(16), dp(14), dp(16), dp(14));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(p);
        return b;
    }

    private Button langBtn(String label, boolean active) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTextColor(active ? Color.WHITE : PLUM);
        b.setBackground(rounded(active ? ROSE : Color.parseColor("#f0e2f7"), 20));
        b.setPadding(dp(22), dp(8), dp(22), dp(8));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(6), 0, dp(6), 0);
        b.setLayoutParams(p);
        return b;
    }
}
