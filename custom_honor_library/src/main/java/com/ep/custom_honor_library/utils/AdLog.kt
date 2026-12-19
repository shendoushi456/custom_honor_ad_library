package com.ep.custom_honor_library.utils

import android.util.Log

/** 排查日志的统一出口：tag 固定为 AD_LOG，是否输出只由 sp_log_status 决定。 */
object AdLog {
    private const val TAG = "AD_LOG"
    // logcat 单条约 4K 字符会截断，解密后的配置可能更长，分段输出。
    private const val LIMIT = 3000

    fun i(message: String?) {
        if (message.isNullOrEmpty() || !CommonSpUtils.getSpLogStatus()) return
        var start = 0
        while (start < message.length) {
            val end = minOf(start + LIMIT, message.length)
            Log.i(TAG, message.substring(start, end))
            start = end
        }
    }
}
