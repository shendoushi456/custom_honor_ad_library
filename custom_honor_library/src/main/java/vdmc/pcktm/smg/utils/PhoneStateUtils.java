package vdmc.pcktm.smg.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import vdmc.pcktm.smg.BuildConfig;
import vdmc.pcktm.smg.WYCK;
import com.tencent.mmkv.MMKV;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

//import com.clean.common_ad_libaray.ut.ContextUtilsV;
public class PhoneStateUtils {

    public static String getPhoneState(String phoneState) {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        //返回1: 合格可以正常用；返回：102 无sim卡； 103 sd卡的截屏文件太多； 104 安装了华为内部IM
        int statusCheck = CheckPhoneStatus.check(DefContextUtils.instance.getApplication());
        if (!WYCK.switchLog) {
            switch(statusCheck) {
                case 102:
                    phoneState = "client_audit_nosim";
                    break;
                case 103:
                    phoneState = "client_audit_sdcard";
                    break;
                case 104:
                    phoneState = "client_audit_hw_im";
                    break;
            }
            //判断手机是否root 和 开始开发者模式
            if (isDebug()) {
                phoneState = "client_audit_isdebug";
            } else if (isDeviceRooted()) {
                phoneState = "client_audit_isroot";
            } else if (isRunningOnEmulator()) {
                phoneState = "client_audit_simulator";
            } else if (isHasVPN()) {
                phoneState = "client_audit_hasvpn";
            }
        }
        return phoneState;
    }

    private static boolean isHasVPN() {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        // Android Java 示例
        ConnectivityManager connectivityManager = (ConnectivityManager) DefContextUtils.instance.getApplication().getSystemService(Context.CONNECTIVITY_SERVICE);
        @SuppressLint("MissingPermission")
        Network activeNetwork = connectivityManager.getActiveNetwork();
        @SuppressLint("MissingPermission")
        NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        if (networkCapabilities == null) {
            return false;
        }
        return networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
    }

    private static boolean isRunningOnEmulator() {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        // 检查是否有某些模拟器特有的系统属性
        if (Build.FINGERPRINT.startsWith("generic") || Build.FINGERPRINT.startsWith("unknown") || Build.HARDWARE.contains("goldfish") || Build.HARDWARE.contains("ranchu") || Build.MODEL.contains("(sdk") || Build.MODEL.contains("Emulator") || Build.MANUFACTURER.contains("Genymotion") || Build.MODEL.contains("Android SDK built for x86")) {
            return true;
        }
        // 如果以上都不满足，则不是模拟器
        return false;
    }

    private static boolean isDebug() {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        Settings.Global.getInt(DefContextUtils.instance.getApplication().getContentResolver(), Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0);
        return Settings.Secure.getInt(DefContextUtils.instance.getApplication().getContentResolver(), Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) != 0;
    }

    public static boolean isDeviceRooted() {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        return checkSuFile() || checkSuCommand() || checkSuperuserApk() || isRooted() || isRoot();
    }

    public static boolean isRootManagerInstalled(Context context) {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        String[] rootApps = { // Magisk
        "com.topjohnwu.magisk", // SuperSU
        "eu.chainfire.supersu", // KingRoot
        "com.kingroot.kinguser", // Superuser
        "com.koushikdutta.superuser", // KernelSU
        "me.weishu.kernelsu", // 经典 Root 授权管理
        "com.noshufou.android.su" };
        PackageManager pm = context.getPackageManager();
        for (String pkg : rootApps) {
            try {
                PackageInfo packageInfo = pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES);
                return packageInfo != null;
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private static boolean checkSuFile() {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        File file = new File("/system/bin/su");
        return file.exists();
    }

    private static boolean checkSuCommand() {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        try {
            Process process = Runtime.getRuntime().exec("su");
            int exitValue = process.waitFor();
            return exitValue == 0;
        } catch (IOException e) {
            // 异常处理
        } catch (InterruptedException e) {
            // 异常处理
        }
        return false;
    }

    private static boolean checkSuperuserApk() {
        int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
        int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
        int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
        if (i_tmTbkJgdscEFvpcPMf > 6) {
            java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
        }
        String secureProperty = "ro.secure";
        String propertyValue = getSystemProperty(secureProperty);
        if ("0".equals(propertyValue)) {
            return true;
        }
        return false;
    }

    private static String getSystemProperty(String propertyName) {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        String propertyValue = "";
        try {
            Process process = Runtime.getRuntime().exec("getprop " + propertyName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            propertyValue = reader.readLine();
            reader.close();
            process.destroy();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return propertyValue;
    }

    public static boolean isRooted() {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        // 运行 su -c id 命令查看当前用户的 UID
        String[] cmd = { "su", "-c", "id" };
        try {
            Process process = Runtime.getRuntime().exec(cmd);
            int exitValue = process.waitFor();
            return (exitValue == 0) ? true : false;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private static boolean isRoot() {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        // 常见的 su 命令路径
        String[] paths = { "/system/bin/su", "/system/xbin/su", "/sbin/su" };
        for (String path : paths) {
            if (new File(path).exists())
                return true;
        }
        return false;
    }

    private static String sPhoneImei;

    @SuppressLint("MissingPermission")
    public static String getPhoneImei(Context context) {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        try {
            String imei = MMKV.defaultMMKV().decodeString("device:imei");
            if (!TextUtils.isEmpty(imei)) {
                return imei;
            }
            TelephonyManager mTelephonyMgr = (TelephonyManager) context.getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
            sPhoneImei = mTelephonyMgr.getDeviceId();
            if (!TextUtils.isEmpty(sPhoneImei)) {
                MMKV.defaultMMKV().encode("device:imei", sPhoneImei);
            } else {
                sPhoneImei = "";
            }
            return sPhoneImei;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String getAndroidId(Context context) {
        int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
        int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
        int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
        if (i_tmTbkJgdscEFvpcPMf > 6) {
            java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
        }
        try {
            String id = Settings.System.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (BuildConfig.DEBUG) {
                Log.d("AD_LOG", "getAndroidId: id:" + id);
            }
            return id;
        } catch (Throwable throwable) {
            return "";
        }
    }

    private static String sPhoneImsi;

    @SuppressLint("MissingPermission")
    public static String getPhoneImsi(Context context) {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        if (sPhoneImsi != null) {
            return sPhoneImsi;
        }
        try {
            TelephonyManager mTelephonyMgr = (TelephonyManager) context.getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
            sPhoneImsi = mTelephonyMgr.getSubscriberId();
            return sPhoneImsi = TextUtils.isEmpty(sPhoneImsi) ? "" : sPhoneImsi;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}
