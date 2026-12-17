package com.rean.gesture;

import android.accessibilityservice.AccessibilityService;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

/** Edge-swipe navigation using Android's dedicated accessibility-overlay window type. */
public class GestureService extends AccessibilityService {
    private WindowManager wm;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private View leftStrip, rightStrip, bottomStrip;
    private static final int EDGE_DP = 20;
    private static final int BOTTOM_DP = 32;
    private static final float SWIPE_DP = 56f;
    private static final long HOLD_MS = 500;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        removeStrips();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        if (wm == null) return;
        DisplayMetrics dm = new DisplayMetrics();
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.view.WindowMetrics metrics = wm.getCurrentWindowMetrics();
            screenSize(metrics.getBounds().width(), metrics.getBounds().height(), dm.density);
        } else {
            // Display#getMetrics is available on supported pre-30 devices.
            @SuppressWarnings("deprecation") android.view.Display display = wm.getDefaultDisplay();
            @SuppressWarnings("deprecation") android.util.DisplayMetrics old = new android.util.DisplayMetrics();
            display.getRealMetrics(old);
            screenSize(old.widthPixels, old.heightPixels, old.density);
        }
    }

    private void screenSize(int width, int height, float density) {
        int edge = Math.max(1, (int)(EDGE_DP * density));
        int bottom = Math.max(1, (int)(BOTTOM_DP * density));
        leftStrip = addStrip(edge, height, Gravity.LEFT | Gravity.TOP, true, false, density);
        rightStrip = addStrip(edge, height, Gravity.RIGHT | Gravity.TOP, true, false, density);
        // Full-width strip is important: gestures work from every point along the bottom edge.
        bottomStrip = addStrip(width, bottom, Gravity.BOTTOM | Gravity.LEFT, false, true, density);
    }

    private View addStrip(int width, int height, int gravity, boolean side, boolean bottom, float density) {
        View view = new View(this);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = gravity;
        final float threshold = SWIPE_DP * density;
        final float[] startX = new float[1], startY = new float[1];
        final boolean[] fired = new boolean[1];
        final Runnable[] hold = new Runnable[1];
        view.setOnTouchListener((v, event) -> {
            switch(event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startX[0]=event.getRawX(); startY[0]=event.getRawY(); fired[0]=false;
                    if(bottom) {
                        hold[0]=()->{if(!fired[0]){fired[0]=true;performGlobalAction(GLOBAL_ACTION_RECENTS);}};
                        handler.postDelayed(hold[0],HOLD_MS);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if(fired[0]) return true;
                    float dx=event.getRawX()-startX[0], dy=event.getRawY()-startY[0];
                    if(side && Math.abs(dx)>threshold && Math.abs(dx)>Math.abs(dy)*1.15f) {
                        fired[0]=true;performGlobalAction(GLOBAL_ACTION_BACK);
                    } else if(bottom && dy < -threshold) {
                        if(hold[0]!=null)handler.removeCallbacks(hold[0]);
                        fired[0]=true;performGlobalAction(GLOBAL_ACTION_HOME);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if(hold[0]!=null)handler.removeCallbacks(hold[0]);
                    return true;
                default:return true;
            }
        });
        try { wm.addView(view,params); return view; }
        catch(Exception e) { return null; }
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { /* Deliberately do not inspect window events. */ }
    @Override public void onInterrupt() { }

    private void removeStrips() {
        if(wm!=null) {
            for(View view:new View[]{leftStrip,rightStrip,bottomStrip}) if(view!=null) {
                try { wm.removeView(view); } catch(Exception ignored) { }
            }
        }
        leftStrip=null;rightStrip=null;bottomStrip=null;
    }

    @Override public void onDestroy() { handler.removeCallbacksAndMessages(null);removeStrips();super.onDestroy(); }
}
