package com.base.wallpaper.utils

import android.content.Context
import android.util.TypedValue

class DensityUtil {
    companion object {
        @JvmStatic
         fun spToPx(spValue: Float, context: Context): Float {
            val resources = context.resources
            val metrics = resources.displayMetrics
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, spValue, metrics)
        }

        @JvmStatic
        fun dpToPx(dpValue: Float, context: Context): Float {
            val resources = context.resources
            val metrics = resources.displayMetrics
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dpValue, metrics)
        }
    }
}