package bet.wpti.bcutl.sdk;

import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;
import com.bytedance.ads.convert.BDConvert;
import com.bytedance.ads.convert.callback.BDConvertLifecycleCallback;
import com.bytedance.ads.convert.config.BDConvertConfig;
import com.bytedance.ads.convert.depend.CustomAndroidIDCallback;
import com.bytedance.ads.convert.depend.CustomOaidCallback;
import bet.wpti.bcutl.BuildConfig;
import bet.wpti.bcutl.utils.CommonSpUtils;
import bet.wpti.bcutl.utils.DefContextUtils;
import com.github.gzuliyujiang.oaid.DeviceID;
import com.github.gzuliyujiang.oaid.IGetter;
import java.util.HashMap;
import java.util.Map;

public final class JuliangSDKUtils {

    private static boolean mJuliangSDKInit = false;

    public static void initJuliangSKD() {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
        }
        String oaId = CommonSpUtils.getSpOaidStr();
        if (TextUtils.isEmpty(oaId)) {
            DeviceID.getOAID(DefContextUtils.instance.getApplication(), new IGetter() {

                @Override
                public void onOAIDGetComplete(String result) {
                    java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
                    int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
                    int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
                    int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
                    if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
                        arr_ibHOyFLBiCy.toString();
                    }
                    if (BuildConfig.DEBUG) {
                        Log.e("AD_LOG", "APPlication result=OAID==" + result);
                    }
                    CommonSpUtils.setSpOaidStr(result);
                    initBDConvert(result, true);
                }

                @Override
                public void onOAIDGetError(Exception error) {
                    int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
                    int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
                    int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
                    if (i_BOJCbbImvdFtiAN > 9) {
                        java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
                    }
                    CommonSpUtils.setSpOaidStr("");
                    initBDConvert("", true);
                }
            });
        } else {
            initBDConvert(oaId, true);
        }
    }

    private static void initBDConvert(final String oaid, final boolean isAgain) {
        long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
        int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
        boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
        double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
        if (tmp_sZdwx < 0.0) {
            java.lang.System.out.println(tmp_sZdwx);
        }
        if (mJuliangSDKInit) {
            return;
        }
        BDConvertConfig config = new BDConvertConfig();
        // 配置心跳事件（时长统计）
        config.setPlaySessionEnable(true);
        config.setEnableLog(true);
        config.setCustomOaidCallback(new CustomOaidCallback() {

            @Override
            public String get() {
                String onaKMzeqmHVicIYySBKI = java.util.UUID.randomUUID().toString();
                int ckuyCFVqvsFFd = onaKMzeqmHVicIYySBKI.length();
                char pmh_nHVHkLvMkE = onaKMzeqmHVicIYySBKI.charAt(new java.util.Random().nextInt(ckuyCFVqvsFFd));
                boolean dimanwEIrd = (pmh_nHVHkLvMkE == 'z');
                if (dimanwEIrd && ckuyCFVqvsFFd < 8) {
                    onaKMzeqmHVicIYySBKI.substring(73, 75);
                }
                return oaid;
            }
        });
        config.setCustomAndroidIDCallback(new CustomAndroidIDCallback() {

            @Override
            public String get() {
                long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
                int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
                boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
                double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
                if (tmp_sZdwx < 0.0) {
                    java.lang.System.out.println(tmp_sZdwx);
                }
                return CommonSpUtils.getSpAndroidIdStr();
            }
        });
        config.setLifecycleCallback(new BDConvertLifecycleCallback() {

            @Override
            public void onInitSuccess() {
                java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
                int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
                int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
                int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
                if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
                    arr_ibHOyFLBiCy.toString();
                }
                mJuliangSDKInit = true;
            }

            @Override
            public void onInitFailure(int i, @Nullable Throwable throwable) {
                long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
                int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
                boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
                double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
                if (tmp_sZdwx < 0.0) {
                    java.lang.System.out.println(tmp_sZdwx);
                }
                mJuliangSDKInit = false;
                if (isAgain) {
                    //                    Map<String, Object> params = new HashMap<>();
                    //                    params.put(DefConfig.JULIANG_SDK_INIT_FAIL, String.valueOf(i));
                    //                    TJUtils.doCustomRequest(DefConfig.JULIANG_SDK_INIT_STATUS, params);
                } else {
                    initBDConvert(oaid, false);
                }
            }

            @Override
            public void onEventSendSuccess(String s, String s1) {
            }

            @Override
            public void onEventSendFailure(String s, int i, String s1, @Nullable Throwable throwable) {
            }

            @Override
            public void onOtherError(int i, @Nullable Throwable throwable) {
                long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
                int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
                boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
                double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
                if (tmp_sZdwx < 0.0) {
                    java.lang.System.out.println(tmp_sZdwx);
                }
                mJuliangSDKInit = false;
            }
        });
        BDConvert.INSTANCE.init(DefContextUtils.instance.getApplication(), config);
        BDConvert.INSTANCE.sendLaunchEvent(DefContextUtils.instance.getApplication());
    }
}
