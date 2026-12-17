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

/**
 * Original implementation: invisible edge strips drawn as accessibility
 * overlays recognise swipes and dispatch Back / Home / Recents through
 * the accessibility global actions. Works with any default launcher,
 * including on HyperOS where native gestures are tied to the stock launcher.
 */
public class GestureService extends AccessibilityService {
    private WindowManager wm;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private View leftStrip, rightStrip, bottomStrip;
    private int screenW, screenH;
    private static final int EDGE_DP = 24;
    private static final float SWIPE_PX = 90f;
    private static final long HOLD_MS = 350;

    @Override public void onServiceConnected() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        DisplayMetrics dm = getResources().getDisplayMetrics();
        screenW = dm.widthPixels;
        screenH = dm.heightPixels;
        int edge = (int) (EDGE_DP * dm.density);
        leftStrip = addStrip(edge, screenH / 2, Gravity.START | Gravity.CENTER_VERTICAL, true, false);
        rightStrip = addStrip(edge, screenH / 2, Gravity.END | Gravity.CENTER_VERTICAL, true, false);
        bottomStrip = addStrip(screenW / 2, edge, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, false, true);
    }

    private View addStrip(int w, int h, int gravity, boolean side, boolean bottom) {
        View v = new View(this);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            w, h,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        p.gravity = gravity;
        final float[] start = new float[2];
        final long[] downAt = new long[1];
        final boolean[] fired = new boolean[1];
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    start[0] = e.getRawX(); start[1] = e.getRawY();
                    downAt[0] = System.currentTimeMillis();
                    fired[0] = false;
                    if (bottom) {
                        handler.postDelayed(() -> {
                            if (!fired[0]) {
                                fired[0] = true;
                                performGlobalAction(GLOBAL_ACTION_RECENTS);
                            }
                        }, HOLD_MS + 250);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (fired[0]) return true;
                    float dx = e.getRawX() - start[0];
                    float dy = e.getRawY() - start[1];
                    if (side && Math.abs(dx) > SWIPE_PX && Math.abs(dx) > Math.abs(dy)) {
                        fired[0] = true;
                        performGlobalAction(GLOBAL_ACTION_BACK);
                    } else if (bottom && dy < -SWIPE_PX) {
                        fired[0] = true;
                        handler.removeCallbacksAndMessages(null);
                        performGlobalAction(GLOBAL_ACTION_HOME);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacksAndMessages(null);
                    return true;
            }
            return false;
        });
        wm.addView(v, p);
        return v;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (wm != null) {
            if (leftStrip != null) wm.removeView(leftStrip);
            if (rightStrip != null) wm.removeView(rightStrip);
            if (bottomStrip != null) wm.removeView(bottomStrip);
        }
        super.onDestroy();
    }
}
