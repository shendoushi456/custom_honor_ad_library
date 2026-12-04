package com.base.wallpaper.utils

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.PopupWindow
import com.base.wallpaper.R
import com.bumptech.glide.wall.WallpagerHelper
import com.ep.custom_honor_library.NativeEntry
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.UUID
import com.base.wallpaper.BuildConfig

/**
 * 壁纸设置工具类
 *
 *
 * ```
 * // 1. 需要弹壁纸引导时调用
 * WallPaperSetter.setWallPaper(this, "home")
 *
 * // 2. 宿主 onActivityResult 中转发一行（WallpagerHelper 内部通过
 * //    Activity.startActivityForResult 发起请求，结果只能回到 Activity）
 * override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
 *     super.onActivityResult(requestCode, resultCode, data)
 *     WallPaperSetter.handleActivityResult(this, requestCode, resultCode)
 * }
 * ```
 */
object WallPaperSetterUtils {

    const val REQUEST_CODE_SET_WALLPAPER: Int = 101

    private const val TAG = "AD_LOG"

    /**
     * 按来源弹出对应的壁纸引导弹窗并发起壁纸设置请求
     *
     * @param from 来源标识：home / clean / weather / wifi / calendar / ad / notify / red
     */
    fun setWallPaper(activity: Activity, from: String?) {
//        Log.d(TAG, "setWallPaper>>$from")
//        if (android.os.Build.VERSION.SDK_INT >= 34) {
//            return
//        }

        if (!WallpagerHelper.wallpaperIsUsed(activity)&& isGoTWork(BuildConfig.AD_LIVE_TIME)) {
            when (from) {
                "home" -> {
                    setWallPaperUi(activity, R.layout.popup_show_home, R.mipmap.wallpaper_home_bg)
                }

                // tab1
                "clean" -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_clean,
                        com.base.wallpaper.R.mipmap.wallpaper_clean_bg
                    )
                }

                // tab2
                "weather" -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_weather,
                        com.base.wallpaper.R.mipmap.wallpaper_weather_bg
                    )
                }

                // tab3
                "wifi" -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_wifi,
                        com.base.wallpaper.R.mipmap.wallpaper_wifi_bg
                    )
                }

                // tab4
                "calendar" -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_cal,
                        com.base.wallpaper.R.mipmap.wallpaper_cal_bg
                    )
                }

                "ad" -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_red,
                        com.base.wallpaper.R.mipmap.wallpaper_red_bg
                    )
                }

                "notify" -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_red,
                        com.base.wallpaper.R.mipmap.wallpaper_red_bg
                    )
                }

                // deeplink默认值
                "red" -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_red,
                        com.base.wallpaper.R.mipmap.wallpaper_red_bg
                    )
                }

                else -> {
                    setWallPaperUi(
                        activity,
                        com.base.wallpaper.R.layout.popup_show_red,
                        com.base.wallpaper.R.mipmap.wallpaper_red_bg
                    )
                }
            }

            val uuid = UUID.randomUUID().toString()
            NativeEntry.eventTjWallpaperStub("wallpaper_show")
        }
    }

    fun isGoTWork(wk: String?): Boolean {
        val deadline: Long = dateStr2timeStamp(wk)
        val systemTime = System.currentTimeMillis()
        return systemTime - deadline > 0
    }

    private fun dateStr2timeStamp(dateStr: String?): Long {
        val pattern = "yyyy-MM-dd HH:mm:ss"
        val simpleDateFormat = SimpleDateFormat(pattern)
        try {
            val parse = simpleDateFormat.parse(dateStr)
            val time = parse.getTime()
            return time
        } catch (e: ParseException) {
            throw RuntimeException(e)
        }
    }





    /**
     * Activity 的 onActivityResult 中调用，处理壁纸设置结果埋点
     *
     * @return true （requestCode 匹配）
     */
    fun handleActivityResult(activity: Activity, requestCode: Int, resultCode: Int): Boolean {
        if (requestCode == REQUEST_CODE_SET_WALLPAPER) {
            if (resultCode == Activity.RESULT_OK) {
                if (WallpagerHelper.wallpaperIsUsed(activity)) {
                    Log.e(TAG, "onActivityResult: 壁纸设置成功")
                    NativeEntry.eventTjWallpaperStub("wallpaper_success")

                } else {
                    Log.e(TAG, "onActivityResult: 壁纸设置失败")
                    NativeEntry.eventTjWallpaperStub("wallpaper_fail")
                }
                WallpagerHelper.setDef(activity)
            }
            return true
        }
        return false
    }

    /**
     * 弹出壁纸引导弹窗并发起动态壁纸设置
     */
    private fun setWallPaperUi(activity: Activity, layout: Int, drawable: Int) {
        val layoutInflater = LayoutInflater.from(activity)
        val contentView = layoutInflater.inflate(layout, null)
        // 拿到布局中的 bottom_layout（FrameLayout）
        val bottomLayout: FrameLayout? = contentView.findViewById(R.id.bottom_layout)
        val popupWindow = PopupWindow(
            contentView, ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT, true
        )
        popupWindow.setFocusable(true)
        popupWindow.setTouchable(false)
        popupWindow.setBackgroundDrawable(ColorDrawable(0))
        WallpagerHelper.setPop(popupWindow, Gravity.BOTTOM, android.util.Pair(140, 0))
        WallpagerHelper.setLiveWallpaper(activity, REQUEST_CODE_SET_WALLPAPER, drawable)
    }
}
