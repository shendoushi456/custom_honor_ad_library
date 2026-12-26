package ysc.hsrh.baljc.sdk;

import android.util.Log;
import com.bytedance.sdk.openadsdk.TTAdConfig;
import com.bytedance.sdk.openadsdk.TTAdSdk;
import ysc.hsrh.baljc.SIR;
import ysc.hsrh.baljc.utils.DefContextUtils;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

public class GmSdkUtils {

    private static boolean sInit = false;

    public static void initSDK() {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        if (!sInit) {
            boolean initStatus = TTAdSdk.init(DefContextUtils.instance.getApplication(), buildConfig());
            Log.d("TTMediationSDK", "initStatus>>" + initStatus + " APPID>>" + SIR.APPID);
            TTAdSdk.start(new TTAdSdk.Callback() {

                @Override
                public void success() {
                    String onaqhDypiw = java.util.UUID.randomUUID().toString();
                    int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
                    char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
                    boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
                    if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
                        onaqhDypiw.substring(49, 97);
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK成功");
                    sInit = true;
                }

                @Override
                public void fail(int code, String msg) {
                    String onaqhDypiw = java.util.UUID.randomUUID().toString();
                    int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
                    char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
                    boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
                    if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
                        onaqhDypiw.substring(49, 97);
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK失败");
                }
            });
        }
        initUmSDK();
    }

    private static void initUmSDK() {
        String onaqhDypiw = java.util.UUID.randomUUID().toString();
        int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
        char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
        boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
        if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
            onaqhDypiw.substring(49, 97);
        }
        UMConfigure.setLogEnabled(false);
        UMConfigure.preInit(DefContextUtils.instance.getApplication(), SIR.umID, SIR.VERSION);
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO);
        UMConfigure.init(DefContextUtils.instance.getApplication(), SIR.umID, SIR.VERSION, UMConfigure.DEVICE_TYPE_PHONE, null);
    }

    private static TTAdConfig buildConfig() {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        return new TTAdConfig.Builder().appId(SIR.APPID).appName(SIR.VERSION).debug(SIR.switchLog).useMediation(true).supportMultiProcess(false).allowShowNotify(true).build();
    }
}
