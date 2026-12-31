package bet.wpti.bcutl.utils;

import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import bet.wpti.bcutl.BuildConfig;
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
        long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
        int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
        boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
        double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
        if (tmp_sZdwx < 0.0) {
            java.lang.System.out.println(tmp_sZdwx);
        }
        MMKV.defaultMMKV().encode(APP_USER_STATUS, firstApp);
    }

    public static boolean getSpLogStatus() {
        long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
        int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
        boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
        double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
        if (tmp_sZdwx < 0.0) {
            java.lang.System.out.println(tmp_sZdwx);
        }
        return MMKV.defaultMMKV().decodeBool(SP_IS_FIRST_APP_STR, false);
    }

    public static void setSpOaidStr(String oaidStr) {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
        }
        MMKV.defaultMMKV().encode(SP_OAID_STR, oaidStr);
    }

    public static String getSpOaidStr() {
        long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
        int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
        boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
        double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
        if (tmp_sZdwx < 0.0) {
            java.lang.System.out.println(tmp_sZdwx);
        }
        return MMKV.defaultMMKV().decodeString(SP_OAID_STR);
    }

    public static void setSpAndroidIdStr(String androidID) {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
        }
        MMKV.defaultMMKV().encode(SP_ANDROID_ID_STR, androidID);
    }

    public static String getSpAndroidIdStr() {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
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
        java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
        int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
        int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
        int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
        if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
            arr_ibHOyFLBiCy.toString();
        }
        MMKV.defaultMMKV().encode(SP_CHANNEL_NUM_STR, channelType);
    }

    public static String getSpChannelNumStr() {
        long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
        int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
        boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
        double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
        if (tmp_sZdwx < 0.0) {
            java.lang.System.out.println(tmp_sZdwx);
        }
        return MMKV.defaultMMKV().decodeString(SP_CHANNEL_NUM_STR, "0");
    }
}
