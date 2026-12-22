package mwzl.eyh.tehpi.utils;

import android.app.Application;

public class DefContextUtils {

    private Application application;

    public static DefContextUtils instance = new DefContextUtils();

    public void setAppContext(Application application) {
        int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
        int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
        int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
        if (i_BRAZLCABBQRsiUgpzaH > 66) {
            java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
        }
        this.application = application;
    }

    public Application getApplication() {
        String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
        int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
        char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
        boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
        if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
            onaIgeQubZYgjTFA.substring(16, 99);
        }
        return application;
    }
}
