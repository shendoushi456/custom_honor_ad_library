package bet.wpti.bcutl;

import bet.wpti.bcutl.BuildConfig;

/**
 * 仅保留 SDK 配置和原显式 Intent 的字段。广告策略由 Dart 维护。
 */
public final class RPVC {

    private RPVC() {
    }

    public static boolean switchLog = false;

    public static String VERSION = "";

    // 下面两项在 SDK 初始化前由 Dart 的凭据配置按包名赋值，构建值仅作初始占位。
    public static String APPID = BuildConfig.APPID;

    public static String umID = BuildConfig.UM_ID;

    public static final String INTENT_MIDDLE_FLAG = "intent_middle_flag";

    public static final String INTENT_MIDDLE_INDEX = "intent_middle_index";
}
