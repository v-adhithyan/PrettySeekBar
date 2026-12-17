package com.avtechlabs.prettyseekbar;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import android.os.SystemClock;

public class PrettySeekBar extends View {
    public interface OnPrettySeekBarChangeListener {
        void onProgressChanged(PrettySeekBar seekBar, int progress, boolean touched);
        void onStartTrackingTouch(PrettySeekBar seekBar);
        void onStopTrackingTouch(PrettySeekBar seekBar);
    }

    public boolean mEnabled = true;
    private OnPrettySeekBarChangeListener listener;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF ring = new RectF();
    private final int outerColor, innerColor;
    private final float density;
    private int maxSeconds;
    private float fraction, initialFraction;
    private boolean tracking, running;
    private long startedAt;
    private final long breathStart = SystemClock.uptimeMillis();

    public PrettySeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.PrettySeekBar);
        try {
            outerColor = a.getColor(R.styleable.PrettySeekBar_outerCircleFillColor, 0xff000000);
            innerColor = a.getColor(R.styleable.PrettySeekBar_innerCircleFillColor, 0xffffffff);
            maxSeconds = Math.max(1, a.getInt(R.styleable.PrettySeekBar_maxProgress, 100));
        } finally {
            a.recycle();
        }
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    private float radius() {
        return Math.min(getWidth(), getHeight()) * 0.32f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float r = radius();
        float stroke = Math.min(6 * density, r * 0.08f);
        // Three seconds in, three seconds out. Keep the touch target stationary.
        float breath = (float) (0.5 - 0.5 * Math.cos((now - breathStart) * Math.PI / 3000));
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(outerColor);
        paint.setAlpha(45);
        canvas.drawCircle(cx, cy, r * (1.06f + 0.17f * breath), paint);
        paint.setColor(innerColor);
        canvas.drawCircle(cx, cy, r * (0.76f + 0.16f * breath), paint);

        float progress = progressAt(now);
        ring.set(cx - r, cy - r, cx + r, cy + r);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(outerColor);
        paint.setAlpha(65);
        canvas.drawOval(ring, paint);
        paint.setColor(outerColor);
        canvas.drawArc(ring, -90, 360 * progress, false, paint);
        double angle = progress * 2 * Math.PI;
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx + r * (float) Math.sin(angle), cy - r * (float) Math.cos(angle),
                stroke * (tracking ? 1.6f : 1.1f), paint);

        if (!isInEditMode()) {
            if (android.os.Build.VERSION.SDK_INT >= 16) postInvalidateOnAnimation();
            else postInvalidateDelayed(16);
        }
    }

    public void setOnPrettySeekBarChangeListener(OnPrettySeekBarChangeListener listener) {
        this.listener = listener;
    }

    public int setMaxProgress(int seconds) {
        maxSeconds = Math.max(1, seconds);
        return (int) (maxSeconds * 1000L / 360);
    }

    private float progressAt(long now) {
        if (!running || tracking) return fraction;
        return Math.min(1f, fraction + (now - startedAt) / (1000f * maxSeconds));
    }

    public void pauseProgress() {
        fraction = progressAt(SystemClock.uptimeMillis());
        running = false;
    }

    public void makeProgress() {
        if (progressAt(SystemClock.uptimeMillis()) >= 1f) {
            fraction = 0;
        } else if (running) {
            return;
        }
        startedAt = SystemClock.uptimeMillis();
        running = true;
    }

    /** Supply playback position directly instead of using the standalone timer. */
    public void setProgressFraction(float value) {
        if (tracking) return;
        running = false;
        fraction = Math.max(0f, Math.min(1f, value));
        invalidate();
    }

    public float getProgressFraction() {
        return progressAt(SystemClock.uptimeMillis());
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float dx = event.getX() - getWidth() / 2f;
        float dy = event.getY() - getHeight() / 2f;
        double distance = Math.hypot(dx, dy);
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            if (!mEnabled || !isEnabled() || Math.abs(distance - radius()) > 24 * density)
                return false;
            initialFraction = fraction = getProgressFraction();
            tracking = true;
            getParent().requestDisallowInterceptTouchEvent(true);
            if (listener != null) listener.onStartTrackingTouch(this);
        }
        if (!tracking) return false;
        if (action == MotionEvent.ACTION_CANCEL) {
            fraction = initialFraction;
        } else if (distance > radius() * 0.25f) {
            double turns = Math.atan2(dx, -dy) / (2 * Math.PI);
            float next = (float) (turns < 0 ? turns + 1 : turns);
            // Clamp a drag crossing twelve o'clock to the nearest endpoint.
            if (action != MotionEvent.ACTION_DOWN && Math.abs(next - fraction) > 0.5f)
                next = fraction > 0.5f ? 1f : 0f;
            fraction = next;
            if (listener != null)
                listener.onProgressChanged(this, Math.round(fraction * maxSeconds), true);
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            tracking = false;
            startedAt = SystemClock.uptimeMillis();
            getParent().requestDisallowInterceptTouchEvent(false);
            if (listener != null) listener.onStopTrackingTouch(this);
        }
        invalidate();
        return true;
    }
}
