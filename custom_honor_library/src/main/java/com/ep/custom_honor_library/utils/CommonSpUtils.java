package com.ep.custom_honor_library.utils;

import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

import com.ep.custom_honor_library.BuildConfig;
import com.tencent.mmkv.MMKV;

/** Android 侧仍使用已有的 MMKV 键，设备标识不传入 Flutter。 */
public final class CommonSpUtils {
    private static final String APP_USER_STATUS = "app_user_status";
    private static final String SP_IS_FIRST_APP_STR = "sp_log_status";
    private static final String SP_ANDROID_ID_STR = "sp_android_id_str";
    private static final String SP_CHANNEL_NUM_STR = "sp_channel_str";
    private static final String SP_OAID_STR = "sp_oaid_str";

    private CommonSpUtils() {}

    public static void setUserStatus(boolean firstApp){
        MMKV.defaultMMKV().encode(APP_USER_STATUS,firstApp);
    }

    public static boolean getSpLogStatus(){
        return MMKV.defaultMMKV().decodeBool(SP_IS_FIRST_APP_STR,false);
    }

    public static void setSpOaidStr(String oaidStr){
        MMKV.defaultMMKV().encode(SP_OAID_STR,oaidStr);
    }

    public static String getSpOaidStr(){
        return MMKV.defaultMMKV().decodeString(SP_OAID_STR);
    }

    public static void setSpAndroidIdStr(String androidID){
        MMKV.defaultMMKV().encode(SP_ANDROID_ID_STR,androidID);
    }

    public static String getSpAndroidIdStr(){
        String androidID = MMKV.defaultMMKV().decodeString(SP_ANDROID_ID_STR, "");
        if (TextUtils.isEmpty(androidID)) {
            androidID = Settings.System.getString(
                    DefContextUtils.instance.getApplication() != null ?
                            DefContextUtils.instance.getApplication().getContentResolver() : null,
                    Settings.Secure.ANDROID_ID);
            setSpAndroidIdStr(androidID);
        }
        if (BuildConfig.DEBUG) {
            Log.d("AD_LOG", "getAndroidId: id:" + androidID);
        }
        return androidID;
    }

    public static void setSpChannelNumStr(String channelType){
        MMKV.defaultMMKV().encode(SP_CHANNEL_NUM_STR,channelType);
    }

    public static String getSpChannelNumStr(){
        return MMKV.defaultMMKV().decodeString(SP_CHANNEL_NUM_STR,"0");
    }
}
