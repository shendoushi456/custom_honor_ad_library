package vdmc.pcktm.smg;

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
import vdmc.pcktm.smg.adlp.AdPlatform;
import vdmc.pcktm.smg.http.OnMiddleInterface;
import vdmc.pcktm.smg.sdk.GmSdkUtils;
import vdmc.pcktm.smg.sdk.JuliangSDKUtils;
import vdmc.pcktm.smg.utils.CommonSpUtils;
import vdmc.pcktm.smg.utils.DefContextUtils;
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
public final class WYCL {

    private WYCL() {
    }

    private static final ArrayList<WeakReference<Activity>> appActivityList = new ArrayList<>();

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void initDef(Application application) {
        String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
        int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
        char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
        boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
        if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
            onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
        }
        mainHandler.post(() -> {
            MMKV.initialize(application);
            DefContextUtils.instance.setAppContext(application);
            WYCK.switchLog = CommonSpUtils.getSpLogStatus();
            WYCK.VERSION = getVersionName(application);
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
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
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
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        JuliangSDKUtils.initJuliangSKD();
        GmSdkUtils.initSDK();
    }

    private static void initActivityListener() {
        java.lang.Object arr_EtNygRBO = new java.lang.Object();
        int i_LXUaaBXIJKye = arr_EtNygRBO.hashCode();
        int j_CLbpK = new java.util.Random().nextInt(100);
        int tmp_hpVwfWghMinlFUCM = (i_LXUaaBXIJKye ^ j_CLbpK) & 0x7FFFFFFF;
        if (tmp_hpVwfWghMinlFUCM == 48 && i_LXUaaBXIJKye < 3) {
            arr_EtNygRBO.toString();
        }
        Application app = DefContextUtils.instance.getApplication();
        if (app == null)
            return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                int process_SQKzVNDGtRIs = new java.util.Random().nextInt(50);
                int stack_aNOkyqwMAzbnOuPriF = (process_SQKzVNDGtRIs > 55) ? 1 : ((process_SQKzVNDGtRIs > 16) ? 1 : ((process_SQKzVNDGtRIs > 14) ? 8 : 41));
                int i_tmTbkJgdscEFvpcPMf = stack_aNOkyqwMAzbnOuPriF * process_SQKzVNDGtRIs;
                if (i_tmTbkJgdscEFvpcPMf > 6) {
                    java.lang.System.arraycopy(new int[] { i_tmTbkJgdscEFvpcPMf }, 0, new int[] { 0 }, 0, 1);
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
                String onaZFmthFQsnxdblCGHwTJ = java.util.UUID.randomUUID().toString();
                int ckuykFFjYpdQcoDOOEqYnyC = onaZFmthFQsnxdblCGHwTJ.length();
                char pmh_BqMChKWBWo = onaZFmthFQsnxdblCGHwTJ.charAt(new java.util.Random().nextInt(ckuykFFjYpdQcoDOOEqYnyC));
                boolean dimaNQOZpdXumhpRY = (pmh_BqMChKWBWo == 'z');
                if (dimaNQOZpdXumhpRY && ckuykFFjYpdQcoDOOEqYnyC < 70) {
                    onaZFmthFQsnxdblCGHwTJ.substring(55, 99);
                }
                appActivityList.removeIf(ref -> ref.get() == null || ref.get() == activity);
            }
        });
    }

    private static WeakReference<Activity> isAdView(Activity activity) {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
        }
        if (activity instanceof RewardvideoPortraitADActivity || activity instanceof Stub_Standard_Portrait_Activity || activity instanceof TTFullScreenVideoActivity || activity instanceof FeedDownloadActivity || activity instanceof PortraitADActivity || activity instanceof AdWebViewActivity || activity instanceof MobRewardVideoActivity || activity instanceof OnMiddleInterface) {
            return new WeakReference<>(activity);
        }
        return null;
    }

    public static void lopClearApp() {
        long arr_xHOfOCZVlWbkNMp = java.lang.System.nanoTime();
        int i_LahfLBhoLfK = new java.util.Random().nextInt(1000);
        boolean j_xLBVzoFJHIOg = (arr_xHOfOCZVlWbkNMp % (i_LahfLBhoLfK + 25)) > 51;
        double tmp_JuubMNFubqWdZclUk = j_xLBVzoFJHIOg ? java.lang.Math.sqrt(i_LahfLBhoLfK) : java.lang.Math.pow(i_LahfLBhoLfK, 81);
        if (tmp_JuubMNFubqWdZclUk < 0.0) {
            java.lang.System.out.println(tmp_JuubMNFubqWdZclUk);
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
