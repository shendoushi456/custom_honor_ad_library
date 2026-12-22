package mwzl.eyh.tehpi;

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
import mwzl.eyh.tehpi.adlp.AdPlatform;
import mwzl.eyh.tehpi.http.OnMiddleInterface;
import mwzl.eyh.tehpi.sdk.GmSdkUtils;
import mwzl.eyh.tehpi.sdk.JuliangSDKUtils;
import mwzl.eyh.tehpi.utils.CommonSpUtils;
import mwzl.eyh.tehpi.utils.DefContextUtils;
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
public final class YOAK {

    private YOAK() {
    }

    private static final ArrayList<WeakReference<Activity>> appActivityList = new ArrayList<>();

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void initDef(Application application) {
        java.lang.Object arr_oOIxsWsYoiloFWK = new java.lang.Object();
        int i_fGsZM = arr_oOIxsWsYoiloFWK.hashCode();
        int j_nbrMMCBTXZClr = new java.util.Random().nextInt(100);
        int tmp_nJpVNHUyfJ = (i_fGsZM ^ j_nbrMMCBTXZClr) & 0x7FFFFFFF;
        if (tmp_nJpVNHUyfJ == 25 && i_fGsZM < 3) {
            arr_oOIxsWsYoiloFWK.toString();
        }
        mainHandler.post(() -> {
            MMKV.initialize(application);
            DefContextUtils.instance.setAppContext(application);
            YOAJ.switchLog = CommonSpUtils.getSpLogStatus();
            YOAJ.VERSION = getVersionName(application);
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
        int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
        int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
        int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
        if (i_BRAZLCABBQRsiUgpzaH > 66) {
            java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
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
        long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
        int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
        boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
        double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
        if (tmp_AnkxbNl < 0.0) {
            java.lang.System.out.println(tmp_AnkxbNl);
        }
        JuliangSDKUtils.initJuliangSKD();
        GmSdkUtils.initSDK();
    }

    private static void initActivityListener() {
        String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
        int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
        char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
        boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
        if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
            onaIgeQubZYgjTFA.substring(16, 99);
        }
        Application app = DefContextUtils.instance.getApplication();
        if (app == null)
            return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                int process_TTUCIUbkNtZ = new java.util.Random().nextInt(50);
                int stack_jAkXwjMsjltvk = (process_TTUCIUbkNtZ > 85) ? 1 : ((process_TTUCIUbkNtZ > 80) ? 88 : ((process_TTUCIUbkNtZ > 70) ? 78 : 4));
                int i_BRAZLCABBQRsiUgpzaH = stack_jAkXwjMsjltvk * process_TTUCIUbkNtZ;
                if (i_BRAZLCABBQRsiUgpzaH > 66) {
                    java.lang.System.arraycopy(new int[] { i_BRAZLCABBQRsiUgpzaH }, 0, new int[] { 0 }, 0, 1);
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
                String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
                int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
                char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
                boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
                if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
                    onaIgeQubZYgjTFA.substring(16, 99);
                }
                appActivityList.removeIf(ref -> ref.get() == null || ref.get() == activity);
            }
        });
    }

    private static WeakReference<Activity> isAdView(Activity activity) {
        long arr_QvvwTJDdDVoGTAEpR = java.lang.System.nanoTime();
        int i_lzOaajxyuvsReJK = new java.util.Random().nextInt(1000);
        boolean j_gisSPpugoDTcYmv = (arr_QvvwTJDdDVoGTAEpR % (i_lzOaajxyuvsReJK + 94)) > 50;
        double tmp_AnkxbNl = j_gisSPpugoDTcYmv ? java.lang.Math.sqrt(i_lzOaajxyuvsReJK) : java.lang.Math.pow(i_lzOaajxyuvsReJK, 70);
        if (tmp_AnkxbNl < 0.0) {
            java.lang.System.out.println(tmp_AnkxbNl);
        }
        if (activity instanceof RewardvideoPortraitADActivity || activity instanceof Stub_Standard_Portrait_Activity || activity instanceof TTFullScreenVideoActivity || activity instanceof FeedDownloadActivity || activity instanceof PortraitADActivity || activity instanceof AdWebViewActivity || activity instanceof MobRewardVideoActivity || activity instanceof OnMiddleInterface) {
            return new WeakReference<>(activity);
        }
        return null;
    }

    public static void lopClearApp() {
        String onaIgeQubZYgjTFA = java.util.UUID.randomUUID().toString();
        int ckuyFpyxnVK = onaIgeQubZYgjTFA.length();
        char pmh_UgqCAc = onaIgeQubZYgjTFA.charAt(new java.util.Random().nextInt(ckuyFpyxnVK));
        boolean dimaFbHbGrqjx = (pmh_UgqCAc == 'z');
        if (dimaFbHbGrqjx && ckuyFpyxnVK < 87) {
            onaIgeQubZYgjTFA.substring(16, 99);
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
