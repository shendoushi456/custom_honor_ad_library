package com.base.wallpaper.view;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

import com.base.wallpaper.R;

public class RippleView extends View {

    @ColorInt
    private int rippleColor = 0xFF2196F3;
    private float maxRadius = 120f;
    private long duration = 800;

    private int strokeWidth = 6;

    private float rippleRadius = 0f;
    private int rippleAlpha = 0;
    private float centerX = 0f;
    private float centerY = 0f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator animator;

    private boolean firstLaunched = false;
    private boolean autoLoop = true; // ✅ 是否自动循环播放

    public RippleView(Context context) {
        this(context, null);
    }

    public RippleView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RippleView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        if (attrs != null) {
            TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.RippleView);
            rippleColor = ta.getColor(R.styleable.RippleView_rippleColor, rippleColor);
            maxRadius = ta.getDimension(R.styleable.RippleView_rippleMaxRadius, maxRadius);
            duration = ta.getInt(R.styleable.RippleView_rippleDuration, (int) duration);
            ta.recycle();
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        paint.setColor(rippleColor);

        initAnimator();
        setWillNotDraw(false);
    }

    private void initAnimator() {
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.setDuration(duration);

        animator.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            rippleRadius = v * maxRadius;
            rippleAlpha = (int) ((1 - v) * 128);
            invalidate();
        });

        animator.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator a) {
            }

            @Override
            public void onAnimationEnd(Animator a) {
                rippleAlpha = 0;
                if (autoLoop) {
                    postDelayed(() -> startRipple(centerX, centerY), 200); // 循环下一次
                }
            }

            @Override
            public void onAnimationCancel(Animator a) {
                rippleAlpha = 0;
            }

            @Override
            public void onAnimationRepeat(Animator a) {
            }
        });
    }

    /**
     * 在 (x, y) 坐标处触发一次水波纹
     */
    public void startRipple(float x, float y) {
        centerX = x;
        centerY = y;
        if (animator.isRunning()) animator.cancel();
        animator.start();
    }

    public void cancelRipple() {
        if (animator != null) animator.cancel();
    }

    public boolean isRippling() {
        return animator != null && animator.isRunning();
    }

    public void setRippleColor(@ColorInt int color) {
        rippleColor = color;
        paint.setColor(color);
    }

    public void setMaxRadius(float radiusPx) {
        maxRadius = radiusPx;
    }

    public void setDuration(long durationMs) {
        duration = durationMs;
        initAnimator();
    }

    public void setAutoLoop(boolean auto) {
        this.autoLoop = auto;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (rippleAlpha > 0) {
            paint.setAlpha(rippleAlpha);
            canvas.drawCircle(centerX, centerY, rippleRadius, paint);
        }
    }

    // ✅ 自动触发水波纹：第一次 layout 完成后立即播放
    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (!firstLaunched) {
            firstLaunched = true;
            post(() -> startRipple(getWidth() / 2f, getHeight() / 2f)); // 居中触发
        }
    }
}
