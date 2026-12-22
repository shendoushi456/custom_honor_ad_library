package mwzl.eyh.tehpi.utils;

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
        long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
        int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
        boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
        double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
        if (tmp_AnkxbNl < 0.0) {
            java.lang.System.out.println(tmp_AnkxbNl);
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
        String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
        int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
        char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
        boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
        if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
            onaIgeQubZYgjTFA.substring(16, 99);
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
        int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
        int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
        int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
        if (i_BRAZLCABBQRsiUgpzaH > 66) {
            java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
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
        java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
        int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
        int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
        int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
        if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
            arr_oOIxsWsYoiloFWK.toString();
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
