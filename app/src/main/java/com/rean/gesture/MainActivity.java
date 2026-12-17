package com.rean.gesture;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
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
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** HyperGesture Fixed setup dashboard. The app never requests screen contents. */
public class MainActivity extends Activity {
    private static final int INK = Color.rgb(30, 27, 45);
    private static final int MUTED = Color.rgb(112, 107, 126);
    private static final int PURPLE = Color.rgb(107, 63, 220);
    private static final int BG = Color.rgb(247, 246, 251);
    private static final int GREEN = Color.rgb(35, 145, 101);
    private SharedPreferences prefs;
    private boolean bn;
    private TextView serviceStatus, overlayStatus, batteryStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("hgf", MODE_PRIVATE);
        // English is the first-run language. The user's selection is remembered.
        bn = prefs.getBoolean("bn", false);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(BG);
        if (Build.VERSION.SDK_INT >= 26) getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        buildUi();
    }

    @Override protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private String t(String bnText, String enText) { return bn ? bnText : enText; }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }

    private GradientDrawable gradient(int a, int b, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a,b});
        d.setCornerRadius(dp(radius)); return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this); v.setText(value); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private LinearLayout column() {
        LinearLayout v = new LinearLayout(this); v.setOrientation(LinearLayout.VERTICAL); return v;
    }

    private LinearLayout card() {
        LinearLayout v = column(); v.setPadding(dp(18),dp(17),dp(18),dp(17));
        v.setBackground(shape(Color.WHITE,20)); v.setElevation(dp(2));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(14); v.setLayoutParams(p);
        return v;
    }

    private void buildUi() {
        LinearLayout page = column(); page.setBackgroundColor(BG);
        page.addView(toolbar());
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false);
        LinearLayout body = column(); body.setPadding(dp(18),dp(20),dp(18),dp(28));
        scroll.addView(body); page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout hero = column(); hero.setPadding(dp(22),dp(22),dp(22),dp(22));
        hero.setBackground(gradient(Color.rgb(69,40,151),Color.rgb(143,66,219),24));
        TextView eyebrow = label(t("জেসচার নেভিগেশন","GESTURE NAVIGATION"),12,Color.rgb(232,220,255),true);
        eyebrow.setLetterSpacing(.08f); hero.addView(eyebrow);
        TextView title = label(t("আপনার নেভিগেশন, আপনার নিয়মে","Navigation, your way"),23,Color.WHITE,true);
        title.setPadding(0,dp(9),0,dp(5)); hero.addView(title);
        TextView sub = label(t("HyperOS-এ আপনার পছন্দের লঞ্চার ব্যবহার করুন। রুট লাগবে না।","Keep the launcher you love on HyperOS. No root needed."),14,Color.rgb(244,237,255),false);
        sub.setLineSpacing(dp(3),1f); hero.addView(sub);
        body.addView(hero);

        LinearLayout status = card();
        LinearLayout heading = new LinearLayout(this); heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(label(t("অনুমতির অবস্থা","PERMISSION STATUS"),13,MUTED,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView refresh=label("↻",22,PURPLE,true); refresh.setGravity(Gravity.CENTER); refresh.setContentDescription(t("রিফ্রেশ","Refresh"));
        refresh.setPadding(dp(10),0,0,0); refresh.setOnClickListener(v->refreshStatus()); heading.addView(refresh); status.addView(heading);
        serviceStatus=label("",14,INK,false); overlayStatus=label("",14,INK,false); batteryStatus=label("",14,INK,false);
        for(TextView row:new TextView[]{serviceStatus,overlayStatus,batteryStatus}) { row.setPadding(0,dp(12),0,0); status.addView(row); }
        body.addView(status);

        LinearLayout how=card(); how.addView(label(t("জেসচার","GESTURES"),13,MUTED,true));
        addInfoRow(how,"↔",t("পাশ থেকে swipe","Swipe from either side"),t("ফিরে যান — Back","Go back — Back"));
        addInfoRow(how,"↑",t("নিচ থেকে swipe up","Swipe up from the bottom"),t("হোম স্ক্রিন — Home","Go home — Home"));
        addInfoRow(how,"⏫",t("নিচে swipe করে ধরে রাখুন","Swipe up and hold"),t("সাম্প্রতিক অ্যাপ — Recents","Recent apps — Recents"));
        body.addView(how);

        LinearLayout setup=card(); setup.addView(label(t("দ্রুত সেটআপ","QUICK SETUP"),13,MUTED,true));
        setup.addView(label(t("প্রতিটি ধাপ খুলে অনুমতি দিন। Android-এর Settings-এ গিয়ে আপনাকে নিজে switch চালু করতে হবে।","Open each step and enable the switch in Android Settings when prompted."),14,INK,false));
        TextView hint=(TextView)setup.getChildAt(1); hint.setLineSpacing(dp(3),1f); hint.setPadding(0,dp(9),0,dp(6));
        body.addView(setup);
        addAction(body,"01",t("Accessibility service","Accessibility service"),t("জেসচার চালু করার মূল অনুমতি","Required to recognize edge swipes"),v->openAccessibility());
        addAction(body,"02",t("Restricted settings","Restricted settings"),t("Android 13+ এ প্রয়োজন হলে অ্যাপ সেটিংস থেকে অনুমতি দিন","On Android 13+, allow restricted settings from App info if prompted"),v->openAppInfo());
        addAction(body,"03",t("ব্যাটারি সীমাবদ্ধতা","Battery optimization"),t("ব্যাকগ্রাউন্ডে নির্ভরযোগ্যভাবে চলতে সাহায্য করে","Helps keep gestures available in the background"),v->openBattery());
        addAction(body,"04",t("ডিফল্ট লঞ্চার","Default launcher"),t("আপনার পছন্দের Home app নির্বাচন করুন","Choose your preferred Home app"),v->openDefaultLauncher());
        addAction(body,"05",t("নেভিগেশন সেটিংস","Navigation settings"),t("ইচ্ছা হলে ৩-বাটন বার লুকিয়ে দিন","Optionally hide the three-button navigation bar"),v->openNavigation());
        addAction(body,"06",t("HyperOS Autostart","HyperOS Autostart"),t("ফোন রিস্টার্টের পর চালু রাখতে (যদি পাওয়া যায়)","Keep it running after reboot (if available)"),v->openAutostart());

        LinearLayout lang=card(); lang.addView(label(t("অ্যাপের ভাষা","APP LANGUAGE"),13,MUTED,true));
        LinearLayout choices=new LinearLayout(this); choices.setPadding(0,dp(10),0,0);
        choices.addView(languageButton("English",!bn,false),new LinearLayout.LayoutParams(0,dp(48),1));
        View gap=new View(this); choices.addView(gap,new LinearLayout.LayoutParams(dp(10),1));
        choices.addView(languageButton("বাংলা",bn,true),new LinearLayout.LayoutParams(0,dp(48),1)); lang.addView(choices); body.addView(lang);
        TextView footer=label("HyperGesture Fixed  •  "+versionName(),12,MUTED,false); footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(6),0,0); body.addView(footer);

        setContentView(page);
    }

    private View toolbar() {
        LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(dp(18),dp(13),dp(10),dp(13));
        bar.setBackgroundColor(Color.WHITE);
        TextView mark=label("↗",23,Color.WHITE,true); mark.setGravity(Gravity.CENTER); mark.setBackground(gradient(Color.rgb(94,54,203),Color.rgb(170,62,205),15));
        bar.addView(mark,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout names=column(); names.setPadding(dp(12),0,0,0);
        names.addView(label("HyperGesture",18,INK,true)); names.addView(label(t("GESTURE NAVIGATION","GESTURE NAVIGATION"),10,MUTED,true));
        bar.addView(names,new LinearLayout.LayoutParams(0,-2,1));
        TextView dots=label("⋮",25,INK,true); dots.setGravity(Gravity.CENTER); dots.setContentDescription(t("আরও বিকল্প","More options"));
        dots.setOnClickListener(this::showMenu); bar.addView(dots,new LinearLayout.LayoutParams(dp(44),dp(48))); return bar;
    }

    private void showMenu(View anchor) {
        PopupMenu menu=new PopupMenu(this,anchor);
        menu.getMenu().add(0,1,0,t("ভাষা পরিবর্তন","Switch language"));
        menu.getMenu().add(0,2,1,t("অ্যাপ সেটিংস","App settings"));
        menu.getMenu().add(0,3,2,t("সম্পর্কে","About"));
        menu.setOnMenuItemClickListener(item->{
            if(item.getItemId()==1){setLanguage(!bn);return true;}
            if(item.getItemId()==2){openAppInfo();return true;}
            if(item.getItemId()==3){showAbout();return true;} return false;
        }); menu.show();
    }

    private void addInfoRow(LinearLayout parent,String glyph,String title,String detail) {
        LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(0,dp(14),0,0);
        TextView icon=label(glyph,21,PURPLE,true); icon.setGravity(Gravity.CENTER); row.addView(icon,new LinearLayout.LayoutParams(dp(36),dp(36)));
        LinearLayout texts=column(); texts.setPadding(dp(12),0,0,0); texts.addView(label(title,15,INK,true));
        TextView sub=label(detail,13,MUTED,false); sub.setPadding(0,dp(2),0,0); texts.addView(sub); row.addView(texts); parent.addView(row);
    }

    private void addAction(LinearLayout parent,String number,String title,String sub,View.OnClickListener click) {
        LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(15),dp(13),dp(14),dp(13));
        row.setBackground(shape(Color.WHITE,17)); row.setElevation(dp(1));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(9); row.setLayoutParams(p);
        TextView n=label(number,12,PURPLE,true); n.setGravity(Gravity.CENTER); n.setBackground(shape(Color.rgb(243,238,255),11)); row.addView(n,new LinearLayout.LayoutParams(dp(39),dp(39)));
        LinearLayout texts=column(); texts.setPadding(dp(13),0,0,0); texts.addView(label(title,15,INK,true));
        TextView caption=label(sub,12,MUTED,false); caption.setPadding(0,dp(3),0,0); texts.addView(caption);
        row.addView(texts,new LinearLayout.LayoutParams(0,-2,1)); TextView arrow=label("›",25,MUTED,false); row.addView(arrow);
        row.setOnClickListener(click); row.setFocusable(true); parent.addView(row);
    }

    private View languageButton(String text,boolean active,boolean bangla) {
        TextView b=label(text,15,active?Color.WHITE:INK,true); b.setGravity(Gravity.CENTER);
        b.setBackground(shape(active?PURPLE:Color.rgb(244,243,248),14)); b.setOnClickListener(v->setLanguage(bangla)); return b;
    }

    private void setLanguage(boolean value){bn=value;prefs.edit().putBoolean("bn",bn).apply();buildUi();}
    private String versionName(){try{PackageInfo p=getPackageManager().getPackageInfo(getPackageName(),0);return "v"+p.versionName;}catch(Exception e){return "v1.4";}}

    private boolean serviceEnabled(){
        String raw=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if(TextUtils.isEmpty(raw))return false;
        String target=new ComponentName(this,GestureService.class).flattenToString();
        for(String item:raw.split(":"))if(target.equalsIgnoreCase(item))return true;
        return false;
    }
    private boolean batteryOk(){try{PowerManager p=(PowerManager)getSystemService(Context.POWER_SERVICE);return p!=null&&p.isIgnoringBatteryOptimizations(getPackageName());}catch(Exception e){return false;}}
    private String state(boolean ok){return ok?"✓  ":"○  ";}
    private void refreshStatus(){if(serviceStatus==null)return;
        boolean s=serviceEnabled(),o=s,b=batteryOk();
        serviceStatus.setText(state(s)+t("Accessibility service "+(s?"চালু":"বন্ধ"),"Accessibility service  "+(s?"On":"Off")));
        overlayStatus.setText(state(o)+t("জেসচার overlay "+(s?"সক্রিয়":"বন্ধ"),"Gesture overlay  "+(s?"Active":"Inactive")));
        batteryStatus.setText(state(b)+t("ব্যাটারি অপ্টিমাইজেশন "+(b?"বন্ধ":"চালু"),"Battery optimization  "+(b?"Off":"On")));
        serviceStatus.setTextColor(s?GREEN:INK);overlayStatus.setTextColor(o?GREEN:INK);batteryStatus.setTextColor(b?GREEN:INK);
    }

    private boolean tryOpen(Intent i){try{if(i.resolveActivity(getPackageManager())==null)return false;startActivity(i);return true;}catch(Exception e){return false;}}
    private void openFirst(String hint,Intent... intents){for(Intent i:intents)if(tryOpen(i))return;Toast.makeText(this,hint,Toast.LENGTH_LONG).show();tryOpen(new Intent(Settings.ACTION_SETTINGS));}
    private Intent component(String pkg,String cls){Intent i=new Intent();i.setComponent(new ComponentName(pkg,cls));return i;}
    private void openAppInfo(){Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()));openFirst("Settings → Apps → HyperGesture Fixed",i);}
    private void openAccessibility(){openFirst(t("Settings → Accessibility → HyperGesture Fixed চালু করুন","Settings → Accessibility → turn on HyperGesture Fixed"),new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}
    private void openBattery(){if(Build.VERSION.SDK_INT<23||batteryOk()){Toast.makeText(this,t("ব্যাটারি অপ্টিমাইজেশন বন্ধ আছে","Battery optimization is already disabled"),Toast.LENGTH_SHORT).show();return;}
        Intent req=new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,Uri.parse("package:"+getPackageName()));openFirst("Settings → Apps → HyperGesture Fixed → Battery → Unrestricted",req,new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));}
    private void openDefaultLauncher(){openFirst("Settings → Apps → Default apps → Home app",new Intent(Settings.ACTION_HOME_SETTINGS),new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));}
    private void openNavigation(){openFirst("Settings → Home screen → System navigation",new Intent("android.settings.NAVIGATION_SETTINGS"),new Intent(Settings.ACTION_DISPLAY_SETTINGS));}
    private void openAutostart(){openFirst("Settings → Apps → Permissions → Autostart",component("com.miui.securitycenter","com.miui.permcenter.autostart.AutoStartManagementActivity"),new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}
    private void showAbout(){new AlertDialog.Builder(this).setTitle(t("সম্পর্কে","About HyperGesture Fixed"))
        .setMessage(t("HyperOS ও অন্যান্য Android ফোনে edge gesture navigation।\n\nপাশ থেকে Back, নিচ থেকে Home, swipe করে ধরে রাখলে Recents। কোনো root, account বা internet দরকার নেই।\n\nAccessibility service শুধু edge gesture শনাক্ত করে; স্ক্রিনের লেখা বা টাইপ করা তথ্য পড়ে না।","Edge gesture navigation for HyperOS and Android.\n\nSwipe from the side for Back, from the bottom for Home, or swipe and hold for Recents. No root, account, or internet required.\n\nThe accessibility service recognizes edge gestures only; it does not read screen content or what you type."))
        .setPositiveButton(t("ঠিক আছে","OK"),null).show();}
}
