package vdmc.pcktm.smg.sdk;

import android.util.Log;
import com.bytedance.sdk.openadsdk.TTAdConfig;
import com.bytedance.sdk.openadsdk.TTAdSdk;
import vdmc.pcktm.smg.WYCK;
import vdmc.pcktm.smg.utils.DefContextUtils;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

public class GmSdkUtils {

    private static boolean sInit = false;

    public static void initSDK() {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        if (!sInit) {
            boolean initStatus = TTAdSdk.init(DefContextUtils.instance.getApplication(), buildConfig());
            Log.d("TTMediationSDK", "initStatus>>" + initStatus + " APPID>>" + WYCK.APPID);
            TTAdSdk.start(new TTAdSdk.Callback() {

                @Override
                public void success() {
                    int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
                    int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
                    int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
                    if (i_tmTbkJgdscEFvpcPMf > 6) {
                        java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK成功");
                    sInit = true;
                }

                @Override
                public void fail(int code, String msg) {
                    String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
                    int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
                    char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
                    boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
                    if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
                        onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK失败");
                }
            });
        }
        initUmSDK();
    }

    private static void initUmSDK() {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        UMConfigure.setLogEnabled(false);
        UMConfigure.preInit(DefContextUtils.instance.getApplication(), WYCK.umID, WYCK.VERSION);
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO);
        UMConfigure.init(DefContextUtils.instance.getApplication(), WYCK.umID, WYCK.VERSION, UMConfigure.DEVICE_TYPE_PHONE, null);
    }

    private static TTAdConfig buildConfig() {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        return new TTAdConfig.Builder().appId(WYCK.APPID).appName(WYCK.VERSION).debug(WYCK.switchLog).useMediation(true).supportMultiProcess(false).allowShowNotify(true).build();
    }
}
