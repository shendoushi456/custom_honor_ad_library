package vdmc.pcktm.smg.utils;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Environment;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import java.io.File;

public class CheckPhoneStatus {

    private static final String TAG = "AD_LOG";

    public static Intent intent = null;

    private static int hasSimCard(Context context) {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        if (context != null) {
            try {
                TelephonyManager telephoneManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
                return telephoneManager.getSimState();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return -1;
    }

    private static int getScreenCount(int nDay, String strPath) {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        if (TextUtils.isEmpty(strPath)) {
            strPath = "/Pictures/Screenshots/";
        }
        int nCount = 0;
        long lLastWeek = System.currentTimeMillis() - (long) nDay * 24 * 3600 * 1000;
        String path = Environment.getExternalStorageDirectory().getPath() + strPath;
        File file = new File(path);
        if (file.exists() && file.isDirectory()) {
            File[] lst = file.listFiles();
            if (lst != null) {
                for (File oneFile : lst) {
                    if (oneFile.lastModified() > lLastWeek) {
                        nCount++;
                    }
                }
            }
        }
        return nCount;
    }

    private static int getVersionCode(Context context, String pkgName) {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        if (context != null) {
            try {
                return context.getPackageManager().getPackageInfo(pkgName, 0).versionCode;
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }
        return 0;
    }

    public static int check(Context context) {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        int nCode = hasSimCard(context);
        if (nCode != 5) {
            Log.d(TAG, "no sim card");
            return 102;
        }
        int[][] arrCount = { { 3, 30 }, { 5, 40 }, { 7, 50 } };
        for (int[] ints : arrCount) {
            nCode = getScreenCount(ints[0], null);
            if (nCode > ints[1]) {
                Log.d(TAG, "3days > 30");
                return 103;
            }
        }
        return 1;
    }
}
