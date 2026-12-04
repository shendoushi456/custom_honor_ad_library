package com.base.wallpaper.utils

import android.os.Build
import android.util.Log


class DeviceInfoUtil {
    // 示例用法
    fun exampleUsage() {
        val manufacturer = deviceManufacturer // 获取制造商
        val brand = deviceBrand // 获取品牌

        // 在Logcat中打印
        // Log.d("DeviceInfo", "制造商: " + manufacturer);
        // Log.d("DeviceInfo", "品牌: " + brand);

        // 或者用于UI显示等
        // TextView manufacturerTextView = findViewById(R.id.manufacturer_text_view);
        // manufacturerTextView.setText("手机厂商: " + manufacturer);
    }

    companion object {
        @JvmStatic
        val deviceManufacturer: String?
            /**
             * 获取手机制造商名称
             * 例如："Samsung", "Huawei", "Xiaomi", "Google"
             * @return 制造商名称
             */
            get() = Build.MANUFACTURER

        @JvmStatic
        val deviceBrand: String?
            /**
             * 获取手机品牌
             * 例如："samsung", "HUAWEI", "xiaomi", "google"
             * @return 品牌名称
             */
            get() = Build.BRAND

        @JvmStatic
        val deviceType: DeviceType?
            get() {
                val brand = deviceBrand
                return when (brand) {
                    "vivo" -> DeviceType.VIVO
                    "OPPO" -> DeviceType.OPPO
                    "HONOR" -> DeviceType.HONOR
                    "xiaomi" -> DeviceType.XIAOMI
                    else -> DeviceType.OTHER
                }
            }
    }



    enum class DeviceType {
        VIVO,
        OPPO,
        //荣耀
        HONOR,
        XIAOMI,
        OTHER
    }


}