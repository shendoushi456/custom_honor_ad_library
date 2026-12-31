package bet.wpti.bcutl.utils;

import android.app.Application;

public class DefContextUtils {

    private Application application;

    public static DefContextUtils instance = new DefContextUtils();

    public void setAppContext(Application application) {
        java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
        int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
        int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
        int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
        if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
            arr_ibHOyFLBiCy.toString();
        }
        this.application = application;
    }

    public Application getApplication() {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
        }
        return application;
    }
}
