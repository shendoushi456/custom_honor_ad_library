package com.base.wallpaper.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import com.base.wallpaper.R;

public class FingerTapView extends View {

    private Bitmap fingerBitmap;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float rotationAngle = 0f;
    private ValueAnimator animator;

    public FingerTapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setBackgroundColor(Color.TRANSPARENT);
        init();
    }

    private void init() {
        fingerBitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.finger);

        // ✅ 连续点击动画，无停顿
        animator = ValueAnimator.ofFloat(0f, -12f, 0f);
        animator.setDuration(800); // 控制节奏
        animator.setInterpolator(new DecelerateInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);

        animator.addUpdateListener(animation -> {
            rotationAngle = (float) animation.getAnimatedValue();
            invalidate();
        });
    }

    public void startAnimation() {
        if (!animator.isStarted()) {
            animator.start();
        }
    }

    public void stopAnimation() {
        if (animator.isRunning()) {
            animator.cancel();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (fingerBitmap == null) return;

        int viewWidth = getWidth();
        int viewHeight = getHeight();

        float scaleRatio = 0.6f;
        int targetWidth = (int) (viewWidth * scaleRatio);
        float aspectRatio = (float) fingerBitmap.getHeight() / fingerBitmap.getWidth();
        int targetHeight = (int) (targetWidth * aspectRatio);

        Bitmap scaled = Bitmap.createScaledBitmap(fingerBitmap, targetWidth, targetHeight, true);

        int pivotX = viewWidth / 2 + targetWidth / 3;
        int pivotY = viewHeight / 2 + targetHeight / 3;

        int drawLeft = viewWidth / 2 - targetWidth / 2;
        int drawTop = viewHeight / 2 - targetHeight / 2;

        canvas.save();
        canvas.rotate(rotationAngle, pivotX, pivotY);
        canvas.drawBitmap(scaled, drawLeft, drawTop, paint);
        canvas.restore();
    }
}
