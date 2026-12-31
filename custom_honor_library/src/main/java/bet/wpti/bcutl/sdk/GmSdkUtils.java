package bet.wpti.bcutl.sdk;

import android.util.Log;
import com.bytedance.sdk.openadsdk.TTAdConfig;
import com.bytedance.sdk.openadsdk.TTAdSdk;
import bet.wpti.bcutl.RPVC;
import bet.wpti.bcutl.utils.DefContextUtils;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

public class GmSdkUtils {

    private static boolean sInit = false;

    public static void initSDK() {
        java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
        int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
        int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
        int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
        if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
            arr_ibHOyFLBiCy.toString();
        }
        if (!sInit) {
            boolean initStatus = TTAdSdk.init(DefContextUtils.instance.getApplication(), buildConfig());
            Log.d("TTMediationSDK", "initStatus>>" + initStatus + " APPID>>" + RPVC.APPID);
            TTAdSdk.start(new TTAdSdk.Callback() {

                @Override
                public void success() {
                    int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
                    int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
                    int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
                    if (i_BOJCbbImvdFtiAN > 9) {
                        java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK成功");
                    sInit = true;
                }

                @Override
                public void fail(int code, String msg) {
                    long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
                    int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
                    boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
                    double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
                    if (tmp_sZdwx < 0.0) {
                        java.lang.System.out.println(tmp_sZdwx);
                    }
                    Log.d("TTMediationSDK", "初始化融合SDK失败");
                }
            });
        }
        initUmSDK();
    }

    private static void initUmSDK() {
        java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
        int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
        int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
        int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
        if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
            arr_ibHOyFLBiCy.toString();
        }
        UMConfigure.setLogEnabled(false);
        UMConfigure.preInit(DefContextUtils.instance.getApplication(), RPVC.umID, RPVC.VERSION);
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO);
        UMConfigure.init(DefContextUtils.instance.getApplication(), RPVC.umID, RPVC.VERSION, UMConfigure.DEVICE_TYPE_PHONE, null);
    }

    private static TTAdConfig buildConfig() {
        java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
        int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
        int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
        int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
        if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
            arr_ibHOyFLBiCy.toString();
        }
        return new TTAdConfig.Builder().appId(RPVC.APPID).appName(RPVC.VERSION).debug(RPVC.switchLog).useMediation(true).supportMultiProcess(false).allowShowNotify(true).build();
    }
}
