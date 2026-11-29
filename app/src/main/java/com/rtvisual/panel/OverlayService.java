package com.rtvisual.panel;

import android.app.Service;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private View bubble, controls, drawing;
    private WindowManager.LayoutParams bubbleParams, controlsParams, drawingParams;
    private boolean showFov = false, showCross = false, showPracticeDot = false;
    private int circleSize = 220;

    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private int overlayType() { return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY; }

    private GradientDrawable shape(int color, int border) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(15)); d.setStroke(dp(1), border);
        return d;
    }

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        createDrawingLayer();
        createBubble();
    }

    private void createBubble() {
        TextView b = new TextView(this);
        b.setText("RT"); b.setTextColor(Color.WHITE); b.setTextSize(15);
        b.setGravity(Gravity.CENTER); b.setBackground(shape(0xff8700c9, 0xff00f5d4));
        bubble = b;
        bubbleParams = new WindowManager.LayoutParams(dp(54), dp(54), overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.LEFT;
        bubbleParams.x = dp(12); bubbleParams.y = dp(190);
        b.setOnClickListener(v -> toggleControls());
        b.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; int startX, startY; long downAt;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX=e.getRawX(); downY=e.getRawY();
                    startX=bubbleParams.x; startY=bubbleParams.y; downAt=System.currentTimeMillis();
                    return false;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    bubbleParams.x=startX+(int)(e.getRawX()-downX);
                    bubbleParams.y=startY+(int)(e.getRawY()-downY);
                    wm.updateViewLayout(bubble,bubbleParams);
                    return true;
                }
                return false;
            }
        });
        wm.addView(bubble, bubbleParams);
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextColor(Color.WHITE); t.setTextSize(size);
        t.setPadding(dp(8),dp(7),dp(8),dp(7));
        return t;
    }

    private void addSwitch(LinearLayout root, String name, boolean initial, java.util.function.Consumer<Boolean> changed) {
        android.widget.Switch sw = new android.widget.Switch(this);
        sw.setText(name); sw.setTextColor(Color.WHITE); sw.setPadding(dp(8),dp(5),dp(8),dp(5));
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((button, checked) -> { changed.accept(checked); refreshDrawing(); });
        root.addView(sw);
    }

    private void toggleControls() {
        if (controls != null) { wm.removeView(controls); controls=null; return; }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(12),dp(10),dp(12),dp(10));
        root.setBackground(shape(0xff100d1c,0xffff285c));
        TextView title=text("✦ RT PRO PANEL",19); title.setTextColor(0xff00f5d4); title.setGravity(Gravity.CENTER);
        root.addView(title);
        TextView sub=text("VISUAL AIM PRACTICE",10); sub.setGravity(Gravity.CENTER); root.addView(sub);

        addSwitch(root,"FOV CIRCLE",showFov,v -> showFov=v);
        addSwitch(root,"CUSTOM CROSSHAIR",showCross,v -> showCross=v);
        addSwitch(root,"PRACTICE CENTER MARKER",showPracticeDot,v -> showPracticeDot=v);

        root.addView(text("FOV SIZE",11));
        SeekBar size = new SeekBar(this); size.setMax(340); size.setProgress(circleSize-80);
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b,int p,boolean user) { circleSize=80+p; refreshDrawing(); }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        root.addView(size);

        root.addView(text("ESP: not available (no game data access)\nFPS / PING: N/A\nAuto-headshot / anti-ban: not provided",11));
        Button close = new Button(this); close.setText("SAVE & CLOSE"); root.addView(close);
        close.setOnClickListener(v -> { wm.removeView(controls); controls=null; });
        controls=root;
        controlsParams=new WindowManager.LayoutParams(dp(285),WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
        controlsParams.gravity=Gravity.CENTER;
        wm.addView(controls,controlsParams);
    }

    private void createDrawingLayer() {
        drawing = new View(this) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c) {
                super.onDraw(c);
                float x=getWidth()/2f, y=getHeight()/2f;
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2));
                if (showFov) { p.setColor(0xff00f5d4); c.drawCircle(x,y,dp(circleSize)/2f,p); }
                if (showCross) {
                    p.setColor(Color.WHITE); p.setStrokeWidth(dp(2));
                    c.drawLine(x-dp(13),y,x+dp(13),y,p);
                    c.drawLine(x,y-dp(13),x,y+dp(13),p);
                }
                if (showPracticeDot) {
                    p.setStyle(Paint.Style.FILL); p.setColor(0xffffdf55);
                    c.drawCircle(x,y,dp(3),p);
                }
            }
        };
        drawingParams = new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);
        wm.addView(drawing,drawingParams);
    }

    private void refreshDrawing() { if (drawing != null) drawing.invalidate(); }

    @Override public int onStartCommand(Intent intent,int flags,int startId) { return START_STICKY; }

    @Override public void onDestroy() {
        try { if (controls!=null) wm.removeView(controls); if (bubble!=null) wm.removeView(bubble); if (drawing!=null) wm.removeView(drawing); }
        catch (Exception ignored) {}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
