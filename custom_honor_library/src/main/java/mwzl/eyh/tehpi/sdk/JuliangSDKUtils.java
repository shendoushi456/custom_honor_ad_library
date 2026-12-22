package mwzl.eyh.tehpi.sdk;

import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;
import com.bytedance.ads.convert.BDConvert;
import com.bytedance.ads.convert.callback.BDConvertLifecycleCallback;
import com.bytedance.ads.convert.config.BDConvertConfig;
import com.bytedance.ads.convert.depend.CustomAndroidIDCallback;
import com.bytedance.ads.convert.depend.CustomOaidCallback;
import mwzl.eyh.tehpi.BuildConfig;
import mwzl.eyh.tehpi.utils.CommonSpUtils;
import mwzl.eyh.tehpi.utils.DefContextUtils;
import com.github.gzuliyujiang.oaid.DeviceID;
import com.github.gzuliyujiang.oaid.IGetter;
import java.util.HashMap;
import java.util.Map;

public final class JuliangSDKUtils {

    private static boolean mJuliangSDKInit = false;

    public static void initJuliangSKD() {
        int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
        int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
        int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
        if (i_BRAZLCABBQRsiUgpzaH > 66) {
            java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
        }
        String oaId = CommonSpUtils.getSpOaidStr();
        if (TextUtils.isEmpty(oaId)) {
            DeviceID.getOAID(DefContextUtils.instance.getApplication(), new IGetter() {

                @Override
                public void onOAIDGetComplete(String result) {
                    long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
                    int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
                    boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
                    double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
                    if (tmp_AnkxbNl < 0.0) {
                        java.lang.System.out.println(tmp_AnkxbNl);
                    }
                    if (BuildConfig.DEBUG) {
                        Log.e("AD_LOG", "APPlication result=OAID==" + result);
                    }
                    CommonSpUtils.setSpOaidStr(result);
                    initBDConvert(result, true);
                }

                @Override
                public void onOAIDGetError(Exception error) {
                    String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
                    int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
                    char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
                    boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
                    if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
                        onaIgeQubZYgjTFA.substring(16, 99);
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
        int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
        int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
        int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
        if (i_BRAZLCABBQRsiUgpzaH > 66) {
            java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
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
                long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
                int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
                boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
                double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
                if (tmp_AnkxbNl < 0.0) {
                    java.lang.System.out.println(tmp_AnkxbNl);
                }
                return oaid;
            }
        });
        config.setCustomAndroidIDCallback(new CustomAndroidIDCallback() {

            @Override
            public String get() {
                long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
                int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
                boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
                double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
                if (tmp_AnkxbNl < 0.0) {
                    java.lang.System.out.println(tmp_AnkxbNl);
                }
                return CommonSpUtils.getSpAndroidIdStr();
            }
        });
        config.setLifecycleCallback(new BDConvertLifecycleCallback() {

            @Override
            public void onInitSuccess() {
                int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
                int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
                int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
                if (i_BRAZLCABBQRsiUgpzaH > 66) {
                    java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
                }
                mJuliangSDKInit = true;
            }

            @Override
            public void onInitFailure(int i, @Nullable Throwable throwable) {
                String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
                int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
                char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
                boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
                if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
                    onaIgeQubZYgjTFA.substring(16, 99);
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
                java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
                int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
                int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
                int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
                if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
                    arr_oOIxsWsYoiloFWK.toString();
                }
                mJuliangSDKInit = false;
            }
        });
        BDConvert.INSTANCE.init(DefContextUtils.instance.getApplication(), config);
        BDConvert.INSTANCE.sendLaunchEvent(DefContextUtils.instance.getApplication());
    }
}
