package com.ep.custom_honor_library

import android.os.Build
import android.text.TextUtils
import java.lang.reflect.Method

object HarmonyOsUtil {

    /**
     * 是否是鸿蒙系统
     */
    fun isHarmonyOS(): Boolean {
        return try {
            val clz = Class.forName("com.huawei.system.BuildEx")
            val method: Method = clz.getMethod("getOsBrand")
            val brand = method.invoke(clz) as String
            "harmony".equals(brand, ignoreCase = true)
        } catch (e: Throwable) {
            false
        }
    }

    /**
     * 获取鸿蒙版本号，例如：4.0.0；非鸿蒙返回空字符串
     */
    fun getHarmonyVersion(): String {
        if (!isHarmonyOS()) return ""
        return getSystemProp("hw_sc.build.platform.version", "")
    }

    /**
     * 判断是否 >= HarmonyOS 4.0.0
     */
    fun isHarmony40OrAbove(): Boolean {
        val verStr = getHarmonyVersion()
        if (TextUtils.isEmpty(verStr)) return false
        return compareVersion(verStr, "4.0.0") >= 0
    }

    /**
     * 版本比较：v1.compare(v2) 大于等于0代表v1>=v2
     */
    private fun compareVersion(v1: String, v2: String): Int {
        val arr1 = v1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }
        val arr2 = v2.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }
        val maxLen = maxOf(arr1.size, arr2.size)
        for (i in 0 until maxLen) {
            val num1 = if (i < arr1.size) arr1[i].toIntOrNull() ?: 0 else 0
            val num2 = if (i < arr2.size) arr2[i].toIntOrNull() ?: 0 else 0
            if (num1 != num2) {
                return num1 - num2
            }
        }
        return 0
    }

    /**
     * 反射读取SystemProperties
     */
    private fun getSystemProp(key: String, def: String): String {
        return try {
            val spClass = Class.forName("android.os.SystemProperties")
            val getMethod = spClass.getDeclaredMethod("get", String::class.java, String::class.java)
            getMethod.invoke(spClass, key, def) as String
        } catch (e: Throwable) {
            def
        }
    }
}
