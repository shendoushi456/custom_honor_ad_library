package mwzl.eyh.tehpi.sdk;

import android.util.Log;
import com.bytedance.sdk.openadsdk.TTAdConfig;
import com.bytedance.sdk.openadsdk.TTAdSdk;
import mwzl.eyh.tehpi.YOAJ;
import mwzl.eyh.tehpi.utils.DefContextUtils;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

public class GmSdkUtils {

    private static boolean sInit = false;

    public static void initSDK() {
        String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
        int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
        char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
        boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
        if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
            onaIgeQubZYgjTFA.substring(16, 99);
        }
        if (!sInit) {
            boolean initStatus = TTAdSdk.init(DefContextUtils.instance.getApplication(), buildConfig());
            Log.d("TTMediationSDK", "initStatus>>" + initStatus + " APPID>>" + YOAJ.APPID);
            TTAdSdk.start(new TTAdSdk.Callback() {

                @Override
                public void success() {
                    java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
                    int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
                    int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
                    int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
                    if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
                        arr_oOIxsWsYoiloFWK.toString();
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK成功");
                    sInit = true;
                }

                @Override
                public void fail(int code, String msg) {
                    String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
                    int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
                    char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
                    boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
                    if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
                        onaIgeQubZYgjTFA.substring(16, 99);
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK失败");
                }
            });
        }
        initUmSDK();
    }

    private static void initUmSDK() {
        java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
        int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
        int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
        int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
        if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
            arr_oOIxsWsYoiloFWK.toString();
        }
        UMConfigure.setLogEnabled(false);
        UMConfigure.preInit(DefContextUtils.instance.getApplication(), YOAJ.umID, YOAJ.VERSION);
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO);
        UMConfigure.init(DefContextUtils.instance.getApplication(), YOAJ.umID, YOAJ.VERSION, UMConfigure.DEVICE_TYPE_PHONE, null);
    }

    private static TTAdConfig buildConfig() {
        int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
        int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
        int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
        if (i_BRAZLCABBQRsiUgpzaH > 66) {
            java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
        }
        return new TTAdConfig.Builder().appId(YOAJ.APPID).appName(YOAJ.VERSION).debug(YOAJ.switchLog).useMediation(true).supportMultiProcess(false).allowShowNotify(true).build();
    }
}
