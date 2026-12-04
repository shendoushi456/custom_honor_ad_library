# wallpaper 模块混淆规则
-keep class com.base.wallpaper.** { *; }

# Lottie
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# MMKV
-keep class com.tencent.mmkv.** { *; }
-dontwarn com.tencent.mmkv.**

# start_wallapager.aar 中的壁纸引导类
-keep class com.bumptech.glide.wall.** { *; }
-dontwarn com.bumptech.glide.wall.**
