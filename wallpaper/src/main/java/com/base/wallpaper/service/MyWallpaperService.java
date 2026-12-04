package com.base.wallpaper.service;

import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.service.wallpaper.WallpaperService;
import android.util.Log; // 导入 Log
import android.view.SurfaceHolder;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;

import com.base.wallpaper.R; // 确保你的 R 文件被正确导入

public class MyWallpaperService extends WallpaperService {

    private static final String TAG = "MyWallpaperEngine"; // 为日志定义一个TAG

    @Override
    public Engine onCreateEngine() {
        return new MyWallpaperEngine();
    }

    private class MyWallpaperEngine extends Engine {

        private boolean isPreviewMode = false;
        private final Handler handler = new Handler();
        private final Runnable drawRunner = this::drawFrame;

        private Paint paint = new Paint();
        private float circleX, circleY;
        private float radius = 50f;
        private int frameDelay = 30;
        private boolean visible = true;
        private int hue = 0;
        private float dx = 5f, dy = 5f;
        private int screenWidth, screenHeight;

        // --- 箭头动画新增成员变量 ---
        private Bitmap arrowBitmap;
        private float arrowBaseY;
        private float arrowAnimatedOffsetY = 0f;
        private ValueAnimator arrowAnimator;
        private final float ARROW_ANIMATION_RANGE = 120f;
        private final long ARROW_ANIMATION_DURATION = 1200;
        // --- 箭头动画新增成员变量结束 ---

        public MyWallpaperEngine() {
            Log.d(TAG, "MyWallpaperEngine constructor called."); // 构造函数日志
            paint.setAntiAlias(true);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            isPreviewMode = isPreview(); // 获取预览状态
            Log.d(TAG, "onCreate: isPreviewMode = " + isPreviewMode);

            if (isPreviewMode) {
                Log.d(TAG, "onCreate: Preview mode ACTIVE. Initializing arrow resources.");
                // 加载箭头图片资源
                try {
                    arrowBitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.wallpaper_arrow);
                    if (arrowBitmap == null) {
                        Log.e(TAG, "onCreate: arrowBitmap is NULL after decoding. Check resource ID and file.");
                    } else {
                        Log.d(TAG, "onCreate: arrowBitmap loaded successfully. Width: " + arrowBitmap.getWidth() + ", Height: " + arrowBitmap.getHeight());
                    }
                } catch (Exception e) {
                    Log.e(TAG, "onCreate: Exception loading arrowBitmap", e);
                }


                // 初始化箭头动画
                arrowAnimator = ValueAnimator.ofFloat(-ARROW_ANIMATION_RANGE / 2f, ARROW_ANIMATION_RANGE / 2f);
                arrowAnimator.setDuration(ARROW_ANIMATION_DURATION);
                arrowAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
                arrowAnimator.setRepeatCount(ValueAnimator.INFINITE);
                arrowAnimator.setRepeatMode(ValueAnimator.REVERSE);

                arrowAnimator.addUpdateListener(animation -> {
                    arrowAnimatedOffsetY = (float) animation.getAnimatedValue();
                    // Log.v(TAG, "Arrow animation update: offset_Y = " + arrowAnimatedOffsetY); // 可以取消注释来查看动画值的变化
                });
                Log.d(TAG, "onCreate: Arrow animator initialized.");
            } else {
                Log.d(TAG, "onCreate: Preview mode INACTIVE.");
            }
        }

        @Override
        public void onDestroy() {
            super.onDestroy();
            Log.d(TAG, "onDestroy called.");
            handler.removeCallbacks(drawRunner);

            if (arrowAnimator != null) {
                arrowAnimator.cancel();
                arrowAnimator = null;
                Log.d(TAG, "onDestroy: Arrow animator cancelled and nulled.");
            }
            if (arrowBitmap != null) {
                arrowBitmap.recycle();
                arrowBitmap = null;
                Log.d(TAG, "onDestroy: Arrow bitmap recycled and nulled.");
            }
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            this.visible = visible;
            Log.d(TAG, "onVisibilityChanged: visible = " + visible + ", isPreviewMode = " + isPreviewMode);
            if (visible) {
                handler.post(drawRunner); // 开始或继续绘制循环
                if (isPreviewMode && arrowAnimator != null) {
                    if (arrowAnimator.isPaused()) {
                        arrowAnimator.resume();
                        Log.d(TAG, "onVisibilityChanged: Arrow animator resumed.");
                    } else if (!arrowAnimator.isRunning()) {
                        // 只有在动画未运行且未暂停时才启动（避免重复启动）
                        arrowAnimator.start();
                        Log.d(TAG, "onVisibilityChanged: Arrow animator started.");
                    }
                }
            } else {
                handler.removeCallbacks(drawRunner); // 停止绘制循环
                if (isPreviewMode && arrowAnimator != null && arrowAnimator.isRunning()) {
                    arrowAnimator.pause();
                    Log.d(TAG, "onVisibilityChanged: Arrow animator paused.");
                }
            }
        }

        // 辅助方法，用于更新屏幕尺寸和计算依赖尺寸的参数
        private void updateDimensionsAndDependentParams(int width, int height) {
            screenWidth = width;
            screenHeight = height;
            Log.d(TAG, "updateDimensions: screenWidth = " + screenWidth + ", screenHeight = " + screenHeight);

            // 重新定位圆圈 (确保它在新的边界内)
            if (circleX == 0 && circleY == 0 && screenWidth > 0 && screenHeight > 0) { // 首次初始化
                circleX = screenWidth / 2f;
                circleY = screenHeight / 2f;
            } else {
                circleX = Math.max(radius, Math.min(screenWidth - radius, circleX));
                circleY = Math.max(radius, Math.min(screenHeight - radius, circleY));
            }


            if (isPreviewMode) {
                if (screenHeight > 0) {
                    // 屏幕高度的三分之二处（即距离底部三分之一）作为箭头的动画中心线
                    // 如果arrowBitmap不为null，可以更精确地定位使其中心在2/3处
                    if (arrowBitmap != null) {
                        arrowBaseY = (screenHeight * (2f / 3f)) - (arrowBitmap.getHeight() / 2f);
                    } else {
                        arrowBaseY = screenHeight * (2f / 3f); // 如果 bitmap 未加载，退而求其次
                    }
                    Log.d(TAG, "updateDimensions: arrowBaseY calculated to " + arrowBaseY);
                } else {
                    Log.w(TAG, "updateDimensions: screenHeight is 0, cannot calculate arrowBaseY correctly.");
                    arrowBaseY = 0; // 或者某个默认值，但很可能导致绘制在屏幕外
                }
            }
        }


        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
            Log.d(TAG, "onSurfaceCreated. Current visibility: " + this.visible);
            // 此时 SurfaceFrame 可能还未完全就绪，width/height 可能是0
            // onSurfaceChanged 会提供正确的尺寸
            // 但我们仍然可以尝试获取一次，并为可能的绘制做准备
            if (getSurfaceHolder().getSurfaceFrame() != null) {
                int currentWidth = getSurfaceHolder().getSurfaceFrame().width();
                int currentHeight = getSurfaceHolder().getSurfaceFrame().height();
                Log.d(TAG, "onSurfaceCreated: Initial surface frame width=" + currentWidth + ", height=" + currentHeight);
                // 如果此时能获取到有效宽高，则更新
                if (currentWidth > 0 && currentHeight > 0) {
                    updateDimensionsAndDependentParams(currentWidth, currentHeight);
                }
            } else {
                Log.w(TAG, "onSurfaceCreated: SurfaceFrame is null.");
            }

            // 确保 drawRunner 和动画在 Surface 创建后且可见时启动
            if (this.visible) {
                handler.post(drawRunner);
                if (isPreviewMode && arrowAnimator != null && !arrowAnimator.isRunning() && !arrowAnimator.isPaused()) {
                    Log.d(TAG, "onSurfaceCreated: Starting arrow animator as surface is created and visible.");
                    arrowAnimator.start();
                }
            }
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            Log.d(TAG, "onSurfaceChanged: format=" + format + ", width=" + width + ", height=" + height);
            // 这是获取和更新屏幕尺寸最可靠的地方
            updateDimensionsAndDependentParams(width, height);

            // 如果壁纸变为可见且动画尚未运行，可以在这里也尝试启动它，
            // 但 onVisibilityChanged 应该已经处理了。为保险起见，可以加一个检查。
            if (this.visible && isPreviewMode && arrowAnimator != null && !arrowAnimator.isRunning() && !arrowAnimator.isPaused()) {
                Log.d(TAG, "onSurfaceChanged: (Re)starting arrow animator if needed.");
                arrowAnimator.start();
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            Log.d(TAG, "onSurfaceDestroyed.");
            visible = false; // 标记为不可见
            handler.removeCallbacks(drawRunner); // 停止绘制
            // onDestroy() 中会处理动画和 Bitmap 的取消/回收
        }

        private void drawFrame() {
            final SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    // Log.v(TAG, "drawFrame: Canvas locked. isPreviewMode = " + isPreviewMode + ", visible = " + visible);

                    if (isPreviewMode) {
                        canvas.drawColor(Color.BLUE); // 预览模式用蓝色清屏

                        // 4. 绘制一些文本 (始终执行)
                        Paint textPaint = new Paint();
                        textPaint.setColor(Color.WHITE);
                        textPaint.setTextSize(40f);
                        textPaint.setTextAlign(Paint.Align.CENTER);
                        if (screenWidth > 0) { // 确保 screenWidth 有效
                            canvas.drawText("动态壁纸 Demo", screenWidth / 2f, 100f, textPaint);
                        }

                        // --- 绘制箭头 ---
                        if (arrowBitmap != null) {
                            if (screenWidth > 0 && screenHeight > 0) { // 确保屏幕尺寸有效
                                float arrowX = screenWidth / 2f - arrowBitmap.getWidth() / 2f;
                                // 当前箭头的Y坐标 = (基准Y坐标，已考虑图片高度使图片中心在基准线上) + 动画产生的偏移量
                                float currentArrowY = arrowBaseY + arrowAnimatedOffsetY;

                                canvas.drawBitmap(arrowBitmap, arrowX, currentArrowY, null);
                                // Log.v(TAG, "drawFrame: Drawing arrow at X=" + arrowX + ", Y=" + currentArrowY +
                                //       " (baseY=" + arrowBaseY + ", offsetY=" + arrowAnimatedOffsetY + ")");
                            } else {
                                Log.w(TAG, "drawFrame: screenWidth or screenHeight is 0 in preview mode, not drawing arrow. W=" + screenWidth + ", H=" + screenHeight);
                            }
                        } else {
                            // 如果 arrowBitmap 为 null，在预览模式下持续打印警告可能帮助定位问题
                            Log.w(TAG, "drawFrame: arrowBitmap is NULL in preview mode. Cannot draw arrow.");
                        }
                        // --- 绘制箭头结束 ---

                    } else {
                        canvas.drawColor(Color.GRAY);
                    }

                    // 2. 更新圆圈状态 (始终执行，除非你只想在非预览模式下显示圆圈)
                    updateCircleState();

                    // 3. 绘制圆圈 (始终执行)
                    paint.setColor(Color.HSVToColor(new float[]{hue, 1f, 1f}));
                    canvas.drawCircle(circleX, circleY, radius, paint);

                } else {
                    Log.w(TAG, "drawFrame: holder.lockCanvas() returned null!");
                }
            } catch (Exception e) {
                Log.e(TAG, "drawFrame: Exception during drawing!", e);
            }
            finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }

            // 移除旧的回调，并计划下一次绘制
            handler.removeCallbacks(drawRunner);
            if (visible) { // 只有在壁纸可见时才继续调度绘制
                handler.postDelayed(drawRunner, frameDelay);
            }
        }

        private void updateCircleState() {
            // 改变色相，实现颜色渐变
            hue = (hue + 2) % 360;

            // 移动圆圈
            circleX += dx;
            circleY += dy;

            // 边界碰撞检测 (确保 screenWidth 和 screenHeight 有效)
            if (screenWidth > 0 && screenHeight > 0) {
                if (circleX - radius < 0 || circleX + radius > screenWidth) {
                    dx = -dx; // 反向
                    circleX += dx * 0.1f; // 轻微调整防止卡在边界，减小调整幅度
                    circleX = Math.max(radius, Math.min(screenWidth - radius, circleX)); // 强制在界内
                }
                if (circleY - radius < 0 || circleY + radius > screenHeight) {
                    dy = -dy; // 反向
                    circleY += dy * 0.1f; // 轻微调整
                    circleY = Math.max(radius, Math.min(screenHeight - radius, circleY)); // 强制在界内
                }
            }
        }
    }
}