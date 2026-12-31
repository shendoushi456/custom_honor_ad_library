package bet.wpti.bcutl.utils;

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
        java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
        int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
        int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
        int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
        if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
            arr_ibHOyFLBiCy.toString();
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
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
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
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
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
        String onaKMzeqmHVicIYySBKI = java.util.UUID.randomUUID().toString();
        int ckuyCFVqvsFFd = onaKMzeqmHVicIYySBKI.length();
        char pmh_nHVHkLvMkE = onaKMzeqmHVicIYySBKI.charAt(new java.util.Random().nextInt(ckuyCFVqvsFFd));
        boolean dimanwEIrd = (pmh_nHVHkLvMkE == 'z');
        if (dimanwEIrd && ckuyCFVqvsFFd < 8) {
            onaKMzeqmHVicIYySBKI.substring(73, 75);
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
