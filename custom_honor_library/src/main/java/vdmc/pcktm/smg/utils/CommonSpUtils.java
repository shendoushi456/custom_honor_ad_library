package vdmc.pcktm.smg.utils;

import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import vdmc.pcktm.smg.BuildConfig;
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
        int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
        int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
        int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
        if (i_tmTbkJgdscEFvpcPMf > 6) {
            java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
        }
        MMKV.defaultMMKV().encode(APP_USER_STATUS, firstApp);
    }

    public static boolean getSpLogStatus() {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        return MMKV.defaultMMKV().decodeBool(SP_IS_FIRST_APP_STR, false);
    }

    public static void setSpOaidStr(String oaidStr) {
        int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
        int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
        int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
        if (i_tmTbkJgdscEFvpcPMf > 6) {
            java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
        }
        MMKV.defaultMMKV().encode(SP_OAID_STR, oaidStr);
    }

    public static String getSpOaidStr() {
        int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
        int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
        int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
        if (i_tmTbkJgdscEFvpcPMf > 6) {
            java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
        }
        return MMKV.defaultMMKV().decodeString(SP_OAID_STR);
    }

    public static void setSpAndroidIdStr(String androidID) {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        MMKV.defaultMMKV().encode(SP_ANDROID_ID_STR, androidID);
    }

    public static String getSpAndroidIdStr() {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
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
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        MMKV.defaultMMKV().encode(SP_CHANNEL_NUM_STR, channelType);
    }

    public static String getSpChannelNumStr() {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        return MMKV.defaultMMKV().decodeString(SP_CHANNEL_NUM_STR, "0");
    }
}
