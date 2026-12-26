package ysc.hsrh.baljc.utils;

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
        String onaqhDypiw = java.util.UUID.randomUUID().toString();
        int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
        char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
        boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
        if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
            onaqhDypiw.substring(49, 97);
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
        java.lang.Object arr_flqGMnKstAZPLFWS = new java.lang.Object();
        int i_XueReelF = arr_flqGMnKstAZPLFWS.hashCode();
        int j_ycZHs = new java.util.Random().nextInt(100);
        int tmp_MDBTMvn = (i_XueReelF ^ j_ycZHs) & 0x7FFFFFFF;
        if (tmp_MDBTMvn == 30 && i_XueReelF < 52) {
            arr_flqGMnKstAZPLFWS.toString();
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
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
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
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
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
