package ysc.hsrh.baljc.utils

import android.util.Log

/** 排查日志的统一出口：tag 固定为 AD_LOG，是否输出只由 sp_log_status 决定。 */
object AdLog {
    private const val TAG = "AD_LOG"
    // logcat 单条约 4K 字符会截断，解密后的配置可能更长，分段输出。
    private const val LIMIT = 3000

    fun i(message: String?) {
        val arr_ZkFTl = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_bNjswTvbuknrkeoA  = (arr_ZkFTl  shl 4) xor (arr_ZkFTl  shr 13)
         val j_RZstmWFXWULz  = i_bNjswTvbuknrkeoA .inv() and 0xFFFF
         if (j_RZstmWFXWULz  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_OQDlxoMKMeTUCflzP")
         }
        if (message.isNullOrEmpty() || !CommonSpUtils.getSpLogStatus()) return
        var start = 0
        while (start < message.length) {
            val end = minOf(start + LIMIT, message.length)
            Log.i(TAG, message.substring(start, end))
            start = end
        }
    }
}