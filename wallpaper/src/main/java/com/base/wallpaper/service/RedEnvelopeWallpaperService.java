package com.base.wallpaper.service;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.SurfaceHolder;

import com.airbnb.lottie.LottieComposition;
import com.airbnb.lottie.LottieCompositionFactory;
import com.airbnb.lottie.LottieDrawable;
import com.airbnb.lottie.LottieTask;
import com.base.wallpaper.R;
import com.base.wallpaper.utils.DensityUtil;
import com.base.wallpaper.utils.DeviceInfoUtil;
import com.base.wallpaper.utils.PermissionUntil;
import com.tencent.mmkv.MMKV;

import androidx.annotation.NonNull;

import java.util.Random;

public class RedEnvelopeWallpaperService extends WallpaperService {

    private static final String TAG = "RedEnvelopeWallpaperEngine";

    @Override
    public Engine onCreateEngine() {
        return new RedEnvelopeWallpaperEngine();
    }


    private class RedEnvelopeWallpaperEngine extends Engine implements Drawable.Callback { // 实现
        // Drawable.Callback

        private boolean isPreviewMode = false;
        private final Handler handler = new Handler();
        private final Runnable drawRunner = this::drawFrame;

        private    int wallpaperRandom = 0;
        private Bitmap bgBitmap;
        private Bitmap bgFlowerBitmap;
        private Bitmap moneyBitmap;

        private Paint paint = new Paint();
        private float circleX, circleY;
        private float radius = 50f;
        private int frameDelay = 16; // 动态壁纸的帧延迟，对于Lottie可以更积极些，约等于60FPS
        private boolean visible = true;
        private int hue = 0;
        private float dx = 5f, dy = 5f;
        private int screenWidth, screenHeight;

        private float moneyBottom = 0;
        private float textSize = 0;
        private float space = 0;
        private float textBottom = 0;

        private float arrowBottom = 0;
        // --- Lottie 箭头动画新增成员变量 ---
        private LottieDrawable arrowLottieDrawable; // 用于显示 Lottie 动画

        private DeviceInfoUtil.DeviceType deviceBrand = DeviceInfoUtil.DeviceType.OTHER;
        // --- Lottie 箭头动画新增成员变量结束 ---

        public RedEnvelopeWallpaperEngine() {
            Log.d(TAG, "RedEnvelopeWallpaperEngine constructor called.");
            paint.setAntiAlias(true);
            paint.setStyle(Paint.Style.FILL);
            arrowLottieDrawable = new LottieDrawable(); // 初始化 LottieDrawable
        }

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            isPreviewMode = isPreview();
            Log.d(TAG, "onCreate: isPreviewMode = " + isPreviewMode);

            if (isPreviewMode) {
                Log.d(TAG, "onCreate: Preview mode ACTIVE. Initializing resources.");

                try {

                    deviceBrand = DeviceInfoUtil.getDeviceType();

                    switch (deviceBrand) {
                        case OPPO:
                            break;
                        case VIVO:

                            break;
                        case HONOR:
                            break;
                        case XIAOMI:
                            break;
                        default:
                            break;
                    }

                      wallpaperRandom = new Random().nextInt(2);
                    Log.i("ddd","wallpaperRandom=="+wallpaperRandom);
                    MMKV.defaultMMKV().encode("wallpaper_type", wallpaperRandom);


                    if (wallpaperRandom == 0){
                        bgBitmap = BitmapFactory.decodeResource(getResources(),
                                R.mipmap.ic_wall_red_bg);
                    }else{
                        bgBitmap = BitmapFactory.decodeResource(getResources(),
                                R.mipmap.funyun_preview_img);
                    }

                    moneyBitmap = BitmapFactory.decodeResource(getResources(),
                            R.mipmap.ic_wall_red_money);

                    textSize = DensityUtil.spToPx(40, getApplicationContext());
                    space = DensityUtil.dpToPx(10, getApplicationContext());

                    // --- 加载 Lottie 动画 ---
                    // 确保 R.raw.lottie_wall_red_arr 指向你的 Lottie JSON 文件
                    LottieTask<LottieComposition> task =
                            LottieCompositionFactory.fromRawRes(getApplicationContext(),
                                    R.raw.lottie_wall_red_arr);
                    task.addListener(composition -> {
                        if (composition != null && arrowLottieDrawable != null) {
                            arrowLottieDrawable.setComposition(composition);
                            arrowLottieDrawable.setRepeatCount(LottieDrawable.INFINITE); // 无限循环
                            arrowLottieDrawable.setCallback(this); // 设置回调以接收动画更新

                            // 如果此时已经可见并且尺寸已知，可以开始播放并更新位置
                            if (visible && screenWidth > 0 && screenHeight > 0) {
//                                updateArrowPosition(); // 更新箭头位置
                                arrowLottieDrawable.playAnimation();
                                Log.d(TAG, "Lottie animation loaded and started after composition" +
                                        " set.");
                            } else if (visible) {
                                arrowLottieDrawable.playAnimation(); // 尺寸未知，但可见，先播放
                                Log.d(TAG, "Lottie animation loaded and started (dimensions " +
                                        "pending).");
                            } else {
                                Log.d(TAG, "Lottie animation loaded, but not visible yet.");
                            }
                            // 主动请求一次绘制，确保 Lottie 动画在加载后能尽快显示（如果壁纸已可见）
                            if (visible) {
                                drawFrame();
                            }
                        } else {
                            Log.e(TAG, "Failed to load Lottie composition from R.raw" +
                                    ".lottie_wall_red_arr");
                            arrowLottieDrawable = null; // 标记加载失败
                        }
                    });
                    task.addFailureListener(throwable -> {
                        Log.e(TAG, "onCreate: LottieCompositionFactory failed for R.raw" +
                                ".lottie_wall_red_arr", throwable);
                        arrowLottieDrawable = null; // 标记加载失败
                    });
                    // --- Lottie 动画加载结束 ---

                } catch (Resources.NotFoundException e) {
                    Log.e(TAG, "onCreate: Resources.NotFoundException. Check your R.mipmap or R" +
                            ".raw IDs.", e);
                    // 相应地将 Bitmap 或 LottieDrawable 设为 null
                    bgBitmap = null;
                    moneyBitmap = null;
                    arrowLottieDrawable = null;
                }
            } else {
                Log.d(TAG, "onCreate: Preview mode INACTIVE.");

                wallpaperRandom = MMKV.defaultMMKV().decodeInt("wallpaper_type", wallpaperRandom);
                if (wallpaperRandom == 0){
                    bgFlowerBitmap = BitmapFactory.decodeResource(getResources(),
                            R.mipmap.ic_wall_red_flower_bg);
                }else{
                    bgFlowerBitmap = BitmapFactory.decodeResource(getResources(),
                            R.mipmap.fuyun_wallpaper_img);
                }
            }
        }

        @Override
        public void onDestroy() {
            super.onDestroy();
            Log.d(TAG, "onDestroy called.");
            handler.removeCallbacks(drawRunner);

            if (bgBitmap != null) {
                bgBitmap.recycle();
                bgBitmap = null;
            }

            if (moneyBitmap != null) {
                moneyBitmap.recycle();
                moneyBitmap = null;
            }

            if (arrowLottieDrawable != null) {
                arrowLottieDrawable.stop(); // 停止动画
                arrowLottieDrawable.setCallback(null); // 移除回调
                arrowLottieDrawable.clearComposition(); // 清除组合，释放内存
                arrowLottieDrawable = null;
                Log.d(TAG, "onDestroy: LottieDrawable stopped and cleared.");
            }
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            this.visible = visible;
            Log.d(TAG,
                    "onVisibilityChanged: visible = " + visible + ", isPreviewMode = " + isPreviewMode);
            if (visible) {
                handler.post(drawRunner); // 开始或继续绘制循环
                if (isPreviewMode && arrowLottieDrawable != null && arrowLottieDrawable.getComposition() != null) {
                    if (!arrowLottieDrawable.isAnimating()) {
                        arrowLottieDrawable.playAnimation(); // 启动Lottie动画
                        Log.d(TAG, "onVisibilityChanged: LottieDrawable animation started.");
                    }
                }
            } else {
                handler.removeCallbacks(drawRunner); // 停止绘制循环
                if (isPreviewMode && arrowLottieDrawable != null && arrowLottieDrawable.isAnimating()) {
                    arrowLottieDrawable.pauseAnimation(); // 暂停Lottie动画 (pause会保留当前帧, stop会重置)
                    Log.d(TAG, "onVisibilityChanged: LottieDrawable animation paused.");
                }
            }
        }

        // 辅助方法，用于更新屏幕尺寸和计算依赖尺寸的参数
        private void updateDimensionsAndDependentParams(int width, int height) {
            screenWidth = width;
            screenHeight = height;
            Log.d(TAG,
                    "updateDimensions: screenWidth = " + screenWidth + ", screenHeight = " + screenHeight);

            if (circleX == 0 && circleY == 0 && screenWidth > 0 && screenHeight > 0) {
                circleX = screenWidth / 2f;
                circleY = screenHeight / 2f;
            } else {
                circleX = Math.max(radius, Math.min(screenWidth - radius, circleX));
                circleY = Math.max(radius, Math.min(screenHeight - radius, circleY));
            }

        }


        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
            Log.d(TAG, "onSurfaceCreated. Current visibility: " + this.visible);
            PermissionUntil.INSTANCE.setHasPermission(true);
            // 尝试获取初始尺寸
            if (getSurfaceHolder().getSurfaceFrame() != null) {
                int currentWidth = getSurfaceHolder().getSurfaceFrame().width();
                int currentHeight = getSurfaceHolder().getSurfaceFrame().height();
                Log.d(TAG, "onSurfaceCreated: Initial surface frame width=" + currentWidth + ", " +
                        "height=" + currentHeight);
                if (currentWidth > 0 && currentHeight > 0) {
                    // 确保在 Lottie composition 加载完成后再进行依赖其尺寸的计算
                    if (arrowLottieDrawable != null && arrowLottieDrawable.getComposition() != null) {
                        updateDimensionsAndDependentParams(currentWidth, currentHeight);
                    } else {
                        // 如果 Lottie 还没加载完，先存下尺寸，等加载完再用
                        screenWidth = currentWidth;
                        screenHeight = currentHeight;
                    }
                }
            } else {
                Log.w(TAG, "onSurfaceCreated: SurfaceFrame is null.");
            }

            if (this.visible) {
                handler.post(drawRunner);
                if (isPreviewMode && arrowLottieDrawable != null && arrowLottieDrawable.getComposition() != null && !arrowLottieDrawable.isAnimating()) {
                    Log.d(TAG, "onSurfaceCreated: Starting LottieDrawable as surface is created " +
                            "and visible.");
                    arrowLottieDrawable.playAnimation();
                }
            }
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            Log.d(TAG,
                    "onSurfaceChanged: format=" + format + ", width=" + width + ", height=" + height);
            // 确保在 Lottie composition 加载完成后再进行依赖其尺寸的计算
            if (arrowLottieDrawable != null && arrowLottieDrawable.getComposition() != null) {
                updateDimensionsAndDependentParams(width, height);
            } else {
                // 如果 Lottie 还没加载完，先存下尺寸，等加载完再用
                screenWidth = width;
                screenHeight = height;
            }


            if (this.visible && isPreviewMode && arrowLottieDrawable != null && arrowLottieDrawable.getComposition() != null && !arrowLottieDrawable.isAnimating()) {
                Log.d(TAG, "onSurfaceChanged: (Re)starting LottieDrawable if needed.");
                arrowLottieDrawable.playAnimation();
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            Log.d(TAG, "onSurfaceDestroyed.");
            visible = false; // 标记为不可见，会影响 drawRunner 和 Lottie 的播放
            handler.removeCallbacks(drawRunner);
            // LottieDrawable 的清理在 onDestroy() 中处理
        }

        private void drawFrame() {
            final SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    if (isPreviewMode) {
                        canvas.drawColor(Color.WHITE); // 预览模式用白色清屏 (之前是蓝色)

                        drawBackground(canvas, bgBitmap);

                        if (wallpaperRandom == 0){
                            drawMoney(canvas);
                            drawText(canvas);
                            drawArrow(canvas);
                            drawShadow(canvas);
                        }


                        // --- 绘制 Lottie 箭头结束 ---

                    } else {
                        canvas.drawColor(Color.WHITE); // 非预览模式用灰色清屏
                        drawBackground(canvas, bgFlowerBitmap);
                    }

                } else {
                    Log.w(TAG, "drawFrame: holder.lockCanvas() returned null!");
                }
            } catch (Exception e) {
                Log.e(TAG, "drawFrame: Exception during drawing!", e);
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }

            handler.removeCallbacks(drawRunner);
            if (visible) {
                // LottieDrawable 会通过 invalidateSelf() -> invalidateDrawable() 触发重绘
                // 我们自己的 handler 主要用于非 Lottie 元素的动画（如小球）或作为备用刷新机制
                handler.postDelayed(drawRunner, frameDelay);
            }
        }

        private void drawBackground(Canvas canvas, Bitmap bitmap) {
            if (bitmap != null && !bitmap.isRecycled()) {
                int bitmapWidth = bitmap.getWidth();
                int bitmapHeight = bitmap.getHeight();
                int canvasWidth = canvas.getWidth();
                int canvasHeight = canvas.getHeight();
                float scaleX = (float) canvasWidth / bitmapWidth;
                float scaleY = (float) canvasHeight / bitmapHeight;
                float scale = Math.max(scaleX, scaleY);
                float scaledWidth = bitmapWidth * scale;
                float scaledHeight = bitmapHeight * scale;
                float left = (canvasWidth - scaledWidth) / 2;
                float top = (canvasHeight - scaledHeight) / 2;
                RectF dstRect = new RectF(left, top, left + scaledWidth, top + scaledHeight);
                canvas.drawBitmap(bitmap, null, dstRect, null);
            }
        }

        /**
         * 绘制阴影
         * 修改为绘制顶部有圆角的阴影矩形
         *
         * @param canvas 画布
         */
        private void drawShadow(Canvas canvas) {
            // 检查设备品牌，仅在VIVO设备上绘制阴影 (保留原逻辑)
            boolean isDraw = deviceBrand == DeviceInfoUtil.DeviceType.VIVO
                    || deviceBrand == DeviceInfoUtil.DeviceType.HONOR
                    || deviceBrand == DeviceInfoUtil.DeviceType.OPPO;
            if (!isDraw) {
                return;
            }

            int canvasWidth = canvas.getWidth();
            int canvasHeight = canvas.getHeight();

            // 计算阴影矩形的位置和尺寸
            // 注意：这里的计算与原代码一致，定义了阴影的整体区域（从arrowBottom到底部）
            int shadowWidth = canvasWidth;
            int shadowHeight = (int) (canvasHeight - arrowBottom);
            int shadowTop = (int) arrowBottom; // 阴影顶部位置
            int shadowLeft = 0;

            // 定义绘制区域的矩形框
            // 这个矩形框是整个需要绘制的形状的边界
            RectF dstRect = new RectF(shadowLeft, shadowTop,
                    shadowLeft + shadowWidth, shadowTop + shadowHeight);

            // 创建一个Path用于绘制带不同圆角的形状
            Path path = new Path();

            // 定义八个角的半径（分别为：左上X, 左上Y, 右上X, 右上Y, 右下X, 右下Y, 左下X, 左下Y）
            // 我们需要顶部有圆角 (radius)，底部是直角 (0)
            float[] radii = {
                    radius, radius,   // 左上角半径 (X轴, Y轴)
                    radius, radius,   // 右上角半径 (X轴, Y轴)
                    0, 0,             // 右下角半径 (X轴, Y轴)
                    0, 0              // 左下角半径 (X轴, Y轴)
            };

            // 将带指定圆角的新矩形添加到Path中
            // Path.Direction.CW 表示顺时针绘制
            path.addRoundRect(dstRect, radii, Path.Direction.CW);

            // 设置绘制颜色
            // 假设 paint 对象已经初始化并且是 Paint.Style.FILL
            paint.setColor(Color.parseColor("#373737B3")); // 原阴影色 #373737

            // 绘制Path
            canvas.drawPath(path, paint);

            // 如果需要重用path对象，可以在绘制后调用 path.reset(); 或 path.rewind();
            // 但在这个方法内部，局部变量path会在方法结束时被垃圾回收，通常不需要显式清理。
        }

        private void drawMoney(Canvas canvas) {
            if (moneyBitmap != null && !moneyBitmap.isRecycled()) {
                int bitmapWidth = moneyBitmap.getWidth();
                // int bitmapHeight = moneyBitmap.getHeight(); // 未使用
                int canvasWidth = canvas.getWidth();
                // int canvasHeight = canvas.getHeight(); // 未使用
                float scaleX = (float) canvasWidth / bitmapWidth;
                // float scaleY = (float) canvasHeight / bitmapHeight; // 未使用
                float scale = scaleX;
                float scaledWidth = bitmapWidth * scale;
                float scaledHeight = moneyBitmap.getHeight() * scale; // 使用 moneyBitmap.getHeight()
                float left = (canvasWidth - scaledWidth) / 2;
                float top = 0;
                moneyBottom = top + scaledHeight;
                RectF dstRect = new RectF(left, top, left + scaledWidth, top + scaledHeight);
                canvas.drawBitmap(moneyBitmap, null, dstRect, null);
            }





        }

        private void drawText(Canvas canvas) {
            Paint textPaint = new Paint();
            textPaint.setColor(Color.parseColor("#FF4938"));
            textPaint.setTextSize(textSize);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setAntiAlias(true);
            if (screenWidth > 0) {
                // 调整文本Y坐标，使其在 moneyBottom 下方一点，并考虑文本自身高度
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float textHeight = fm.descent - fm.ascent; // 文本总高度
                // moneyBottom 是图片的底部，文本应该绘制在其下方
                // Y坐标是文本的基线，所以 moneyBottom + (fm.bottom - fm.top)/2 + fm.descent (近似居中)
                // 或者简单地在 moneyBottom 下方一点
                float textY = moneyBottom - textSize * 0.2f; // 稍微向下调整，具体值可能需要微调
                textBottom = textHeight + textY;
                canvas.drawText("自动领取现金红包", screenWidth / 2f, textY, textPaint);
            }
        }

        private void drawArrow(Canvas canvas) {
            // --- 绘制 Lottie 箭头 ---
            if (arrowLottieDrawable != null && arrowLottieDrawable.getComposition() != null) {
                if (screenWidth > 0 && screenHeight > 0) {
                    // 边界应该已经在 updateArrowPosition 中设置好了
                    // 如果 LottieDrawable 没有固有尺寸，setBounds 在这里或 updateArrowPosition
                    // 中必须正确设置
                    // 例如，如果需要在这里动态计算和设置边界：
                    int lottieWidth = arrowLottieDrawable.getIntrinsicWidth();
                    int lottieHeight = arrowLottieDrawable.getIntrinsicHeight();
//                                Log.e(TAG,
//                                        "lottieWidth: " + lottieWidth + " lottieHeight:" +
//                                        lottieHeight);
                    if (lottieWidth <= 0)
                        lottieWidth = (int) (screenWidth * 0.2f); // 默认宽度
                    if (lottieHeight <= 0)
                        lottieHeight = (int) (screenHeight * 0.1f); // 默认高度
                    float arrowX = screenWidth / 2f - lottieWidth / 2f;
                    // arrowBaseY 应该由
                    // updateArrowPosition/updateDimensionsAndDependentParams 计算

                    canvas.save();

                    int lottieWidthZoom = (int) (lottieWidth * 0.5);
                    int lottieHeightZoom = (int) (lottieHeight * 0.5);

                    float x = screenWidth / 2f - lottieWidthZoom / 2f;

                    float arrowTop = textBottom + space;
                    arrowBottom = arrowTop + lottieHeightZoom;

                    canvas.translate(x, arrowTop);

                    arrowLottieDrawable.setBounds(0, 0, lottieWidthZoom,
                            lottieHeightZoom);

                    arrowLottieDrawable.draw(canvas); // 绘制Lottie动画的当前帧
                    canvas.restore();
                } else {
                    Log.w(TAG, "drawFrame: screenWidth or screenHeight is 0 in " +
                            "preview mode, not drawing Lottie. W=" + screenWidth + "," +
                            " H=" + screenHeight);
                }
            } else {
                // Log.w(TAG, "drawFrame: arrowLottieDrawable is NULL or composition
                // not set in preview mode. Cannot draw Lottie.");
                // 在加载完成前，这个日志可能会频繁打印，可以考虑移除或减少频率
            }
        }

        // --- Drawable.Callback 实现 ---
        @Override
        public void invalidateDrawable(@NonNull Drawable who) {
            // 当 LottieDrawable 的一帧发生变化时，它会调用此方法
            // 我们需要重新绘制整个场景
            if (who == arrowLottieDrawable) {
                drawFrame(); // 请求重绘
            }
        }

        @Override
        public void scheduleDrawable(@NonNull Drawable who, @NonNull Runnable what, long when) {
            // Lottie 可能用这个来安排未来的事情
            if (who == arrowLottieDrawable) {
                handler.postAtTime(what, who, when);
            }
        }

        @Override
        public void unscheduleDrawable(@NonNull Drawable who, @NonNull Runnable what) {
            if (who == arrowLottieDrawable) {
                handler.removeCallbacks(what, who);
            }
        }
        // --- Drawable.Callback 实现结束 ---
    }
}