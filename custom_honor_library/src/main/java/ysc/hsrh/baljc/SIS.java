package ysc.hsrh.baljc;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.baidu.mobads.sdk.api.MobRewardVideoActivity;
import com.byazt.rp.Stub_Standard_Portrait_Activity;
import com.bytedance.sdk.openadsdk.core.component.reward.activity.TTFullScreenVideoActivity;
import ysc.hsrh.baljc.adlp.AdPlatform;
import ysc.hsrh.baljc.http.OnMiddleInterface;
import ysc.hsrh.baljc.sdk.GmSdkUtils;
import ysc.hsrh.baljc.sdk.JuliangSDKUtils;
import ysc.hsrh.baljc.utils.CommonSpUtils;
import ysc.hsrh.baljc.utils.DefContextUtils;
import com.kwad.sdk.api.proxy.app.AdWebViewActivity;
import com.kwad.sdk.api.proxy.app.FeedDownloadActivity;
import com.meituan.android.walle.WalleChannelReader;
import com.qq.e.ads.PortraitADActivity;
import com.qq.e.ads.RewardvideoPortraitADActivity;
import com.tencent.mmkv.MMKV;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * 保留 SDK 初始化顺序及原生窗口清理，策略和统计由现有 Flutter 插件接管。
 */
public final class SIS {

    private SIS() {
    }

    private static final ArrayList<WeakReference<Activity>> appActivityList = new ArrayList<>();

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void initDef(Application application) {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        mainHandler.post(() -> {
            MMKV.initialize(application);
            DefContextUtils.instance.setAppContext(application);
            SIR.switchLog = CommonSpUtils.getSpLogStatus();
            SIR.VERSION = getVersionName(application);
            initActivityListener();
            CommonSpUtils.setSpChannelNumStr(WalleChannelReader.getChannel(application, "9"));
            // SDK 接入参数按包名由 Dart 的凭据配置提供，取得后再按原顺序初始化。
            AdPlatform.sdkIds(() -> {
                initSDK();
                AdPlatform.initialize();
            });
        });
    }

    public static String getVersionName(Context context) {
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
        }
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), 0);
            return pi.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "unknown";
        }
    }

    private static void initSDK() {
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
        }
        JuliangSDKUtils.initJuliangSKD();
        GmSdkUtils.initSDK();
    }

    private static void initActivityListener() {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        Application app = DefContextUtils.instance.getApplication();
        if (app == null)
            return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                int process_zhQqex = new java.util.Random().nextInt(50);
                int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
                int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
                if (i_OzTuizaabm > 72) {
                    java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
                }
                WeakReference<Activity> adView = isAdView(activity);
                if (adView != null) {
                    appActivityList.add(adView);
                }
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                java.lang.Object arr_flqGMnKstAZPLFWS = new java.lang.Object();
                int i_XueReelF = arr_flqGMnKstAZPLFWS.hashCode();
                int j_ycZHs = new java.util.Random().nextInt(100);
                int tmp_MDBTMvn = (i_XueReelF ^ j_ycZHs) & 0x7FFFFFFF;
                if (tmp_MDBTMvn == 30 && i_XueReelF < 52) {
                    arr_flqGMnKstAZPLFWS.toString();
                }
                appActivityList.removeIf(ref -> ref.get() == null || ref.get() == activity);
            }
        });
    }

    private static WeakReference<Activity> isAdView(Activity activity) {
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
        }
        if (activity instanceof RewardvideoPortraitADActivity || activity instanceof Stub_Standard_Portrait_Activity || activity instanceof TTFullScreenVideoActivity || activity instanceof FeedDownloadActivity || activity instanceof PortraitADActivity || activity instanceof AdWebViewActivity || activity instanceof MobRewardVideoActivity || activity instanceof OnMiddleInterface) {
            return new WeakReference<>(activity);
        }
        return null;
    }

    public static void lopClearApp() {
        String onaqhDypiw = java.util.UUID.randomUUID().toString();
        int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
        char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
        boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
        if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
            onaqhDypiw.substring(49, 97);
        }
        Iterator<WeakReference<Activity>> it = appActivityList.iterator();
        while (it.hasNext()) {
            Activity activity = it.next().get();
            it.remove();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.finish();
            }
        }
    }
}
