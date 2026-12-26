package ysc.hsrh.baljc.sdk;

import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;
import com.bytedance.ads.convert.BDConvert;
import com.bytedance.ads.convert.callback.BDConvertLifecycleCallback;
import com.bytedance.ads.convert.config.BDConvertConfig;
import com.bytedance.ads.convert.depend.CustomAndroidIDCallback;
import com.bytedance.ads.convert.depend.CustomOaidCallback;
import ysc.hsrh.baljc.BuildConfig;
import ysc.hsrh.baljc.utils.CommonSpUtils;
import ysc.hsrh.baljc.utils.DefContextUtils;
import com.github.gzuliyujiang.oaid.DeviceID;
import com.github.gzuliyujiang.oaid.IGetter;
import java.util.HashMap;
import java.util.Map;

public final class JuliangSDKUtils {

    private static boolean mJuliangSDKInit = false;

    public static void initJuliangSKD() {
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
        }
        String oaId = CommonSpUtils.getSpOaidStr();
        if (TextUtils.isEmpty(oaId)) {
            DeviceID.getOAID(DefContextUtils.instance.getApplication(), new IGetter() {

                @Override
                public void onOAIDGetComplete(String result) {
                    String onaqhDypiw = java.util.UUID.randomUUID().toString();
                    int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
                    char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
                    boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
                    if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
                        onaqhDypiw.substring(49, 97);
                    }
                    if (BuildConfig.DEBUG) {
                        Log.e("AD_LOG", "APPlication result=OAID==" + result);
                    }
                    CommonSpUtils.setSpOaidStr(result);
                    initBDConvert(result, true);
                }

                @Override
                public void onOAIDGetError(Exception error) {
                    long arr_RTDXjF = java.lang.System.nanoTime();
                    int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
                    boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
                    double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
                    if (tmp_OTmCOXsvxqaKsp < 0.0) {
                        java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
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
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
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
                String onaqhDypiw = java.util.UUID.randomUUID().toString();
                int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
                char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
                boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
                if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
                    onaqhDypiw.substring(49, 97);
                }
                return oaid;
            }
        });
        config.setCustomAndroidIDCallback(new CustomAndroidIDCallback() {

            @Override
            public String get() {
                String onaqhDypiw = java.util.UUID.randomUUID().toString();
                int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
                char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
                boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
                if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
                    onaqhDypiw.substring(49, 97);
                }
                return CommonSpUtils.getSpAndroidIdStr();
            }
        });
        config.setLifecycleCallback(new BDConvertLifecycleCallback() {

            @Override
            public void onInitSuccess() {
                java.lang.Object arr_flqGMnKstAZPLFWS = new java.lang.Object();
                int i_XueReelF = arr_flqGMnKstAZPLFWS.hashCode();
                int j_ycZHs = new java.util.Random().nextInt(100);
                int tmp_MDBTMvn = (i_XueReelF ^ j_ycZHs) & 0x7FFFFFFF;
                if (tmp_MDBTMvn == 30 && i_XueReelF < 52) {
                    arr_flqGMnKstAZPLFWS.toString();
                }
                mJuliangSDKInit = true;
            }

            @Override
            public void onInitFailure(int i, @Nullable Throwable throwable) {
                int process_zhQqex = new java.util.Random().nextInt(50);
                int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
                int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
                if (i_OzTuizaabm > 72) {
                    java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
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
                String onaqhDypiw = java.util.UUID.randomUUID().toString();
                int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
                char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
                boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
                if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
                    onaqhDypiw.substring(49, 97);
                }
                mJuliangSDKInit = false;
            }
        });
        BDConvert.INSTANCE.init(DefContextUtils.instance.getApplication(), config);
        BDConvert.INSTANCE.sendLaunchEvent(DefContextUtils.instance.getApplication());
    }
}
