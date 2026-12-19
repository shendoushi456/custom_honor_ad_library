package vdmc.pcktm.smg.sdk;

import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;
import com.bytedance.ads.convert.BDConvert;
import com.bytedance.ads.convert.callback.BDConvertLifecycleCallback;
import com.bytedance.ads.convert.config.BDConvertConfig;
import com.bytedance.ads.convert.depend.CustomAndroidIDCallback;
import com.bytedance.ads.convert.depend.CustomOaidCallback;
import vdmc.pcktm.smg.BuildConfig;
import vdmc.pcktm.smg.utils.CommonSpUtils;
import vdmc.pcktm.smg.utils.DefContextUtils;
import com.github.gzuliyujiang.oaid.DeviceID;
import com.github.gzuliyujiang.oaid.IGetter;
import java.util.HashMap;
import java.util.Map;

public final class JuliangSDKUtils {

    private static boolean mJuliangSDKInit = false;

    public static void initJuliangSKD() {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        String oaId = CommonSpUtils.getSpOaidStr();
        if (TextUtils.isEmpty(oaId)) {
            DeviceID.getOAID(DefContextUtils.instance.getApplication(), new IGetter() {

                @Override
                public void onOAIDGetComplete(String result) {
                    long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
                    int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
                    boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
                    double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
                    if (tmp_JuubMNFubqWdZclUk < 0.0) {
                        java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
                    }
                    if (BuildConfig.DEBUG) {
                        Log.e("AD_LOG", "APPlication result=OAID==" + result);
                    }
                    CommonSpUtils.setSpOaidStr(result);
                    initBDConvert(result, true);
                }

                @Override
                public void onOAIDGetError(Exception error) {
                    int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
                    int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
                    int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
                    if (i_tmTbkJgdscEFvpcPMf > 6) {
                        java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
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
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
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
                java.lang.Object arr_EtNygRBO = new java.lang.Object();
                int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
                int j_CLbpK = new java.util.Random().nextInt(100);
                int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
                if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
                    arr_EtNygRBO.toString();
                }
                return oaid;
            }
        });
        config.setCustomAndroidIDCallback(new CustomAndroidIDCallback() {

            @Override
            public String get() {
                String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
                int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
                char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
                boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
                if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
                    onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
                }
                return CommonSpUtils.getSpAndroidIdStr();
            }
        });
        config.setLifecycleCallback(new BDConvertLifecycleCallback() {

            @Override
            public void onInitSuccess() {
                long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
                int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
                boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
                double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
                if (tmp_JuubMNFubqWdZclUk < 0.0) {
                    java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
                }
                mJuliangSDKInit = true;
            }

            @Override
            public void onInitFailure(int i, @Nullable Throwable throwable) {
                int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
                int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
                int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
                if (i_tmTbkJgdscEFvpcPMf > 6) {
                    java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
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
                long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
                int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
                boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
                double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
                if (tmp_JuubMNFubqWdZclUk < 0.0) {
                    java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
                }
                mJuliangSDKInit = false;
            }
        });
        BDConvert.INSTANCE.init(DefContextUtils.instance.getApplication(), config);
        BDConvert.INSTANCE.sendLaunchEvent(DefContextUtils.instance.getApplication());
    }
}
