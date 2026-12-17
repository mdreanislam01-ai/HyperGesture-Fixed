package com.rean.gesture;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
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
            "১) Accessibility সেটিংসে HyperGesture Fixed চালু করুন\n"
            + "   (আগে Settings → Apps → HyperGesture Fixed → ⋮ → Allow restricted settings দিতে হতে পারে)\n"
            + "২) পছন্দের লঞ্চারটি ডিফল্ট করুন\n"
            + "৩) নেভিগেশন সেটিংসে গিয়ে ৩-বাটন বার লুকান (gesture অপশন বেছে নিন)\n\n"
            + "নোট: ফোন রিস্টার্ট বা লঞ্চার বদলালে HyperOS বাটন বার ফিরিয়ে আনতে পারে — তখন ৩ নম্বর ধাপ আবার করুন।",
            "1) Turn on HyperGesture Fixed in Accessibility settings\n"
            + "   (you may first need Settings → Apps → HyperGesture Fixed → ⋮ → Allow restricted settings)\n"
            + "2) Set your favourite launcher as default\n"
            + "3) Hide the 3-button bar in navigation settings (choose the gesture option)\n\n"
            + "Note: after a restart or launcher change HyperOS may bring the button bar back — repeat step 3.")));
        root.addView(setupCard);

        root.addView(btn(t("১) Accessibility চালু করুন", "1) Turn on Accessibility"), true, v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        root.addView(btn(t("২) ডিফল্ট লঞ্চার বেছে নিন", "2) Choose default launcher"), false, v ->
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS))));
        root.addView(btn(t("৩) নেভিগেশন সেটিংস (বাটন লুকান)", "3) Navigation settings (hide buttons)"), false, v -> {
            try { startActivity(new Intent("android.settings.NAVIGATION_SETTINGS")); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        }));
        root.addView(btn(t("অ্যাপ সেটিংস (Allow restricted settings)", "App settings (Allow restricted settings)"), false, v -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        }));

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
                case 2:
                    Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    i.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(i);
                    return true;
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

    private String statusText() {
        return serviceEnabled()
            ? t("✅ জেসচার সার্ভিস চালু আছে", "✅ Gesture service is ON")
            : t("⚠️ জেসচার সার্ভিস বন্ধ — নিচের ১ নম্বর বাটনে চালু করুন",
                "⚠️ Gesture service is OFF — turn it on with button 1 below");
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
