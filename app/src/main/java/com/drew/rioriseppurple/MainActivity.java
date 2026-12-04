package com.drew.rioriseppurple;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(12, 10, 22);
    private static final int PANEL = Color.rgb(25, 20, 43);
    private static final int PURPLE = Color.rgb(174, 92, 255);
    private static final int MUTED = Color.rgb(169, 159, 190);
    private EspPreview preview;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(28));
        page.setBackgroundColor(BG);
        scroll.addView(page);

        TextView eyebrow = text("PURPLE EDITION  •  BUILD 0.1.0", 11, PURPLE, true);
        page.addView(eyebrow);
        TextView title = text("RIO RISE ESP", 28, Color.WHITE, true);
        LinearLayout.LayoutParams titleLp = params(-1, -2);
        titleLp.topMargin = dp(7);
        page.addView(title, titleLp);
        TextView subtitle = text("Painel visual independente de demonstração", 13, MUTED, false);
        page.addView(subtitle);

        TextView notice = text("MODO SIMULADOR  •  DADOS FICTÍCIOS", 11, Color.rgb(220, 190, 255), true);
        notice.setGravity(Gravity.CENTER);
        notice.setBackground(round(PANEL, dp(12)));
        notice.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams noticeLp = params(-1, -2);
        noticeLp.topMargin = dp(20);
        page.addView(notice, noticeLp);

        preview = new EspPreview(this);
        preview.setBackground(round(Color.rgb(17, 14, 30), dp(18)));
        LinearLayout.LayoutParams previewLp = params(-1, dp(360));
        previewLp.topMargin = dp(14);
        page.addView(preview, previewLp);

        TextView controlsTitle = text("ELEMENTOS DO PAINEL", 12, MUTED, true);
        LinearLayout.LayoutParams ct = params(-1, -2);
        ct.topMargin = dp(22);
        page.addView(controlsTitle, ct);

        addToggle(page, "Caixas dos personagens", true, 0);
        addToggle(page, "Nomes fictícios", true, 1);
        addToggle(page, "Linhas de referência", true, 2);
        addToggle(page, "Distâncias simuladas", true, 3);

        TextView footer = text("Esta versão usa apenas alvos desenhados localmente. Não se conecta ao Rio Rise, não lê memória do jogo e não interfere no aplicativo original.", 12, MUTED, false);
        footer.setPadding(dp(2), dp(18), dp(2), 0);
        page.addView(footer);
        setContentView(scroll);
    }

    private void addToggle(LinearLayout parent, String label, boolean checked, final int mode) {
        Switch sw = new Switch(this);
        sw.setText(label);
        sw.setTextColor(Color.WHITE);
        sw.setTextSize(14);
        sw.setChecked(checked);
        sw.setPadding(dp(4), dp(9), dp(4), dp(9));
        sw.setButtonTintList(null);
        sw.setOnCheckedChangeListener((button, value) -> {
            preview.setOption(mode, value);
        });
        parent.addView(sw, params(-1, -2));
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private android.graphics.drawable.GradientDrawable round(int color, int radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private LinearLayout.LayoutParams params(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }

    private static class EspPreview extends View {
        private final Paint p = new Paint(3);
        private boolean[] enabled = {true, true, true, true};
        private final String[] names = {"PLAYER_01", "PLAYER_02", "PLAYER_03"};
        private final String[] distances = {"12.4 m", "28.7 m", "41.2 m"};
        private final float[][] positions = {{0.24f,0.39f},{0.68f,0.32f},{0.53f,0.68f}};

        EspPreview(Activity a) { super(a); }
        void setOption(int i, boolean value) { enabled[i] = value; invalidate(); }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1); p.setColor(Color.rgb(54,43,76));
            for(int x=0;x<w;x+=dp(28)) c.drawLine(x,0,x,h,p);
            for(int y=0;y<h;y+=dp(28)) c.drawLine(0,y,w,y,p);
            p.setStyle(Paint.Style.FILL);
            p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            p.setTextSize(dp(10)); p.setColor(MUTED);
            c.drawText("CAMPO DE TESTE • ALVOS FICTÍCIOS",dp(14),dp(22),p);

            float originX=w/2, originY=h-dp(25);
            for(int i=0;i<positions.length;i++) {
                float x=w*positions[i][0], y=h*positions[i][1];
                float bw=dp(56), bh=dp(94);
                RectF box=new RectF(x-bw/2,y-bh/2,x+bw/2,y+bh/2);
                if(enabled[2]) {
                    p.setColor(Color.argb(150,174,92,255)); p.setStrokeWidth(dp(1));
                    c.drawLine(originX,originY,x,y+bh/2,p);
                }
                if(enabled[0]) {
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.7f)); p.setColor(PURPLE);
                    c.drawRoundRect(box,dp(5),dp(5),p);
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(Color.argb(30,174,92,255)); c.drawRoundRect(box,dp(5),dp(5),p);
                }
                if(enabled[1]) {
                    p.setColor(Color.WHITE); p.setTextSize(dp(10)); p.setTypeface(Typeface.DEFAULT_BOLD);
                    String name=names[i]; c.drawText(name,x-p.measureText(name)/2,y-bh/2-dp(8),p);
                }
                if(enabled[3]) {
                    p.setColor(Color.rgb(207,174,255)); p.setTextSize(dp(10)); p.setTypeface(Typeface.DEFAULT);
                    String d=distances[i]; c.drawText(d,x-p.measureText(d)/2,y+bh/2+dp(14),p);
                }
            }
            p.setColor(PURPLE); p.setTextSize(dp(10)); p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText("PURPLE ESP PREVIEW",dp(14),h-dp(12),p);
        }
    }
}
