package mwzl.eyh.tehpi.utils;

import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import mwzl.eyh.tehpi.BuildConfig;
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
        long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
        int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
        boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
        double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
        if (tmp_AnkxbNl < 0.0) {
            java.lang.System.out.println(tmp_AnkxbNl);
        }
        MMKV.defaultMMKV().encode(APP_USER_STATUS, firstApp);
    }

    public static boolean getSpLogStatus() {
        java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
        int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
        int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
        int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
        if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
            arr_oOIxsWsYoiloFWK.toString();
        }
        return MMKV.defaultMMKV().decodeBool(SP_IS_FIRST_APP_STR, false);
    }

    public static void setSpOaidStr(String oaidStr) {
        java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
        int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
        int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
        int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
        if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
            arr_oOIxsWsYoiloFWK.toString();
        }
        MMKV.defaultMMKV().encode(SP_OAID_STR, oaidStr);
    }

    public static String getSpOaidStr() {
        int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
        int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
        int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
        if (i_BRAZLCABBQRsiUgpzaH > 66) {
            java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
        }
        return MMKV.defaultMMKV().decodeString(SP_OAID_STR);
    }

    public static void setSpAndroidIdStr(String androidID) {
        long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
        int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
        boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
        double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
        if (tmp_AnkxbNl < 0.0) {
            java.lang.System.out.println(tmp_AnkxbNl);
        }
        MMKV.defaultMMKV().encode(SP_ANDROID_ID_STR, androidID);
    }

    public static String getSpAndroidIdStr() {
        String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
        int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
        char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
        boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
        if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
            onaIgeQubZYgjTFA.substring(16, 99);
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
        java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
        int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
        int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
        int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
        if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
            arr_oOIxsWsYoiloFWK.toString();
        }
        MMKV.defaultMMKV().encode(SP_CHANNEL_NUM_STR, channelType);
    }

    public static String getSpChannelNumStr() {
        long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
        int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
        boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
        double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
        if (tmp_AnkxbNl < 0.0) {
            java.lang.System.out.println(tmp_AnkxbNl);
        }
        return MMKV.defaultMMKV().decodeString(SP_CHANNEL_NUM_STR, "0");
    }
}
