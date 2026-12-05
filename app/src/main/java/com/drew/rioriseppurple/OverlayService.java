package com.drew.rioriseppurple;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private static final String CHANNEL_ID = "purple_overlay";
    private WindowManager windowManager;
    private View overlayView;
    private View overlayBody;
    private boolean minimized;

    @Override public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        Intent openApp = new Intent(this, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(
                this, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Purple Overlay ativo")
                .setContentText("Painel flutuante independente em execução")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentIntent(pending)
                .setOngoing(true)
                .build();
        startForeground(1001, notification);
        showOverlay();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (overlayView == null) showOverlay();
        return START_STICKY;
    }

    private void showOverlay() {
        if (overlayView != null) return;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(10), dp(12), dp(10));
        root.setBackgroundColor(Color.rgb(24, 17, 42));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label("FXZIN67  •  PURPLE", 13, Color.rgb(210, 170, 255), true);
        header.addView(title, new LinearLayout.LayoutParams(0, dp(38), 1));

        TextView minimize = action("—");
        TextView close = action("×");
        header.addView(minimize, new LinearLayout.LayoutParams(dp(38), dp(38)));
        header.addView(close, new LinearLayout.LayoutParams(dp(38), dp(38)));
        root.addView(header);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, dp(8), 0, dp(2));
        TextView status = label("PAINEL FLUTUANTE ATIVO", 12, Color.WHITE, true);
        body.addView(status);
        TextView detail = label("Modo independente • dados locais de demonstração", 10,
                Color.rgb(180, 166, 205), false);
        LinearLayout.LayoutParams detailLp = new LinearLayout.LayoutParams(-2, -2);
        detailLp.topMargin = dp(5);
        body.addView(detail, detailLp);
        root.addView(body);
        overlayBody = body;

        minimize.setOnClickListener(v -> {
            minimized = !minimized;
            overlayBody.setVisibility(minimized ? View.GONE : View.VISIBLE);
            minimize.setText(minimized ? "+" : "—");
        });
        close.setOnClickListener(v -> stopSelf());

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                dp(270), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(18);
        params.y = dp(110);

        final int[] start = new int[2];
        final float[] touch = new float[2];
        header.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                start[0] = params.x;
                start[1] = params.y;
                touch[0] = event.getRawX();
                touch[1] = event.getRawY();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                params.x = start[0] + (int) (event.getRawX() - touch[0]);
                params.y = start[1] + (int) (event.getRawY() - touch[1]);
                windowManager.updateViewLayout(root, params);
                return true;
            }
            return event.getAction() == MotionEvent.ACTION_UP;
        });

        overlayView = root;
        windowManager.addView(overlayView, params);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Purple Overlay", NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Notificação do painel flutuante");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private TextView action(String value) {
        TextView view = label(value, 20, Color.WHITE, true);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onDestroy() {
        if (windowManager != null && overlayView != null) {
            try { windowManager.removeView(overlayView); } catch (IllegalArgumentException ignored) { }
        }
        overlayView = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
