package ysc.hsrh.baljc.utils;

import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import ysc.hsrh.baljc.BuildConfig;
import com.tencent.mmkv.MMKV;

/**
 * Android 侧仍使用已有的 MMKV 键，设备标识不传入 Flutter。
 */
public final class CommonSpUtils {

    private static final String APP_USER_STATUS = "app_user_status";

    private static final String SP_IS_FIRST_APP_STR = "sp_log_status";

    private static final String SP_ANDROID_ID_STR = "sp_android_id_str";

    private static final String SP_CHANNEL_NUM_STR = "sp_channel_str";

    private static final String SP_OAID_STR = "sp_oaid_str";

    private CommonSpUtils() {
    }

    public static void setUserStatus(boolean firstApp) {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        MMKV.defaultMMKV().encode(APP_USER_STATUS, firstApp);
    }

    public static boolean getSpLogStatus() {
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
        }
        return MMKV.defaultMMKV().decodeBool(SP_IS_FIRST_APP_STR, false);
    }

    public static void setSpOaidStr(String oaidStr) {
        String onaqhDypiw = java.util.UUID.randomUUID().toString();
        int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
        char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
        boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
        if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
            onaqhDypiw.substring(49, 97);
        }
        MMKV.defaultMMKV().encode(SP_OAID_STR, oaidStr);
    }

    public static String getSpOaidStr() {
        java.lang.Object arr_flqGMnKstAZPLFWS = new java.lang.Object();
        int i_XueReelF = arr_flqGMnKstAZPLFWS.hashCode();
        int j_ycZHs = new java.util.Random().nextInt(100);
        int tmp_MDBTMvn = (i_XueReelF ^ j_ycZHs) & 0x7FFFFFFF;
        if (tmp_MDBTMvn == 30 && i_XueReelF < 52) {
            arr_flqGMnKstAZPLFWS.toString();
        }
        return MMKV.defaultMMKV().decodeString(SP_OAID_STR);
    }

    public static void setSpAndroidIdStr(String androidID) {
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
        }
        MMKV.defaultMMKV().encode(SP_ANDROID_ID_STR, androidID);
    }

    public static String getSpAndroidIdStr() {
        String onaqhDypiw = java.util.UUID.randomUUID().toString();
        int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
        char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
        boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
        if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
            onaqhDypiw.substring(49, 97);
        }
        String androidID = MMKV.defaultMMKV().decodeString(SP_ANDROID_ID_STR, "");
        if (TextUtils.isEmpty(androidID)) {
            androidID = Settings.System.getString(DefContextUtils.instance.getApplication() != null ? DefContextUtils.instance.getApplication().getContentResolver() : null, Settings.Secure.ANDROID_ID);
            setSpAndroidIdStr(androidID);
        }
        if (BuildConfig.DEBUG) {
            Log.d("AD_LOG", "getAndroidId: id:" + androidID);
        }
        return androidID;
    }

    public static void setSpChannelNumStr(String channelType) {
        String onaqhDypiw = java.util.UUID.randomUUID().toString();
        int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
        char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
        boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
        if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
            onaqhDypiw.substring(49, 97);
        }
        MMKV.defaultMMKV().encode(SP_CHANNEL_NUM_STR, channelType);
    }

    public static String getSpChannelNumStr() {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        return MMKV.defaultMMKV().decodeString(SP_CHANNEL_NUM_STR, "0");
    }
}
