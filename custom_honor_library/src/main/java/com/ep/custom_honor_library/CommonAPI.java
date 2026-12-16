package com.ep.custom_honor_library;

/** 仅保留 SDK 配置和原显式 Intent 的字段。广告策略由 Dart 维护。 */
public final class CommonAPI {
    private CommonAPI() {}

    public static boolean switchLog = false;
    public static String APP_RELEASE_APPID = BuildConfig.RELEASE_APPID;
    public static String RELEASE_SSK = BuildConfig.RELEASE_SSK;
    public static String VERSION = "";
    public static String HOST = BuildConfig.HOST;
    public static String APPID = BuildConfig.APPID;
    public static String umID = BuildConfig.UM_ID;

    public static final String INTENT_MIDDLE_FLAG = "intent_middle_flag";
    public static final String INTENT_MIDDLE_INDEX = "intent_middle_index";
}
