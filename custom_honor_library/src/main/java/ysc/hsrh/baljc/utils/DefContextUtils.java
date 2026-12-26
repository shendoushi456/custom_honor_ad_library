package ysc.hsrh.baljc.utils;

import android.app.Application;

public class DefContextUtils {

    private Application application;

    public static DefContextUtils instance = new DefContextUtils();

    public void setAppContext(Application application) {
        java.lang.Object arr_flqGMnKstAZPLFWS = new java.lang.Object();
        int i_XueReelF = arr_flqGMnKstAZPLFWS.hashCode();
        int j_ycZHs = new java.util.Random().nextInt(100);
        int tmp_MDBTMvn = (i_XueReelF ^ j_ycZHs) & 0x7FFFFFFF;
        if (tmp_MDBTMvn == 30 && i_XueReelF < 52) {
            arr_flqGMnKstAZPLFWS.toString();
        }
        this.application = application;
    }

    public Application getApplication() {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        return application;
    }
}
