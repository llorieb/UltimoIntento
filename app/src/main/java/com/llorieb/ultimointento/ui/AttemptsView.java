package com.llorieb.ultimointento.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.llorieb.ultimointento.R;

/** Draws the remaining attempts inside the fixed-size portrait card. */
public final class AttemptsView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF strip = new RectF();
    private final Path star = new Path();
    private int remaining;
    private int total;
    private boolean victory;

    public AttemptsView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setAttempts(int remaining, int total) {
        this.remaining = remaining;
        this.total = total;
        victory = false;
        setContentDescription(getResources().getString(R.string.attempts_left, remaining, total));
        invalidate();
    }

    public void showVictory() {
        victory = true;
        setContentDescription(getResources().getString(R.string.victory_title));
        invalidate();
    }

    private int activeColor() {
        switch (remaining) {
            case 1: return 0xFFE82839;
            case 2: return 0xFFFF8000;
            case 3: return 0xFFFFBA00;
            default: return 0xFF105BC0;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float inset = getResources().getDisplayMetrics().density;
        float corner = Math.min(9 * inset, centerY);
        strip.set(inset, -corner, getWidth() - inset, getHeight() - inset);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFF6F9FF);
        canvas.drawRoundRect(strip, corner, corner, paint);
        if (victory) {
            drawStar(canvas, centerX, centerY);
            return;
        }
        if (total == 0) return;
        float spacing = Math.min(getWidth() * 0.78f / total, getHeight() * 0.72f);
        float radius = spacing * 0.32f;
        paint.setStrokeWidth(Math.max(1f, radius * 0.22f));
        for (int i = 0; i < total; i++) {
            boolean active = i < remaining;
            paint.setStyle(active ? Paint.Style.FILL : Paint.Style.STROKE);
            paint.setColor(active ? activeColor() : 0xFF7486A0);
            canvas.drawCircle(centerX + (i - (total - 1) / 2f) * spacing, centerY, radius, paint);
        }
    }

    private void drawStar(Canvas canvas, float x, float y) {
        star.rewind();
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5;
            float radius = y * (i % 2 == 0 ? 0.8f : 0.4f);
            float px = x + radius * (float) Math.sin(angle);
            float py = y - radius * (float) Math.cos(angle);
            if (i == 0) star.moveTo(px, py);
            else star.lineTo(px, py);
        }
        star.close();
        paint.setColor(0xFFFFC928);
        canvas.drawPath(star, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(y * 0.09f);
        paint.setColor(0xFF172440);
        canvas.drawPath(star, paint);
    }
}
