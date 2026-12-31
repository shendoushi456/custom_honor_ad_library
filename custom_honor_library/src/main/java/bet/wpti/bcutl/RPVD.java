package bet.wpti.bcutl;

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
import bet.wpti.bcutl.adlp.AdPlatform;
import bet.wpti.bcutl.http.OnMiddleInterface;
import bet.wpti.bcutl.sdk.GmSdkUtils;
import bet.wpti.bcutl.sdk.JuliangSDKUtils;
import bet.wpti.bcutl.utils.CommonSpUtils;
import bet.wpti.bcutl.utils.DefContextUtils;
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
public final class RPVD {

    private RPVD() {
    }

    private static final ArrayList<WeakReference<Activity>> appActivityList = new ArrayList<>();

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void initDef(Application application) {
        String onaKMzeqmHVicIYySBKI = java.util.UUID.randomUUID().toString();
        int ckuyCFVqvsFFd = onaKMzeqmHVicIYySBKI.length();
        char pmh_nHVHkLvMkE = onaKMzeqmHVicIYySBKI.charAt(new java.util.Random().nextInt(ckuyCFVqvsFFd));
        boolean dimanwEIrd = (pmh_nHVHkLvMkE == 'z');
        if (dimanwEIrd && ckuyCFVqvsFFd < 8) {
            onaKMzeqmHVicIYySBKI.substring(73, 75);
        }
        mainHandler.post(() -> {
            MMKV.initialize(application);
            DefContextUtils.instance.setAppContext(application);
            RPVC.switchLog = CommonSpUtils.getSpLogStatus();
            RPVC.VERSION = getVersionName(application);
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
        long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
        int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
        boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
        double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
        if (tmp_sZdwx < 0.0) {
            java.lang.System.out.println(tmp_sZdwx);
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
        String onaKMzeqmHVicIYySBKI = java.util.UUID.randomUUID().toString();
        int ckuyCFVqvsFFd = onaKMzeqmHVicIYySBKI.length();
        char pmh_nHVHkLvMkE = onaKMzeqmHVicIYySBKI.charAt(new java.util.Random().nextInt(ckuyCFVqvsFFd));
        boolean dimanwEIrd = (pmh_nHVHkLvMkE == 'z');
        if (dimanwEIrd && ckuyCFVqvsFFd < 8) {
            onaKMzeqmHVicIYySBKI.substring(73, 75);
        }
        JuliangSDKUtils.initJuliangSKD();
        GmSdkUtils.initSDK();
    }

    private static void initActivityListener() {
        long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
        int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
        boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
        double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
        if (tmp_sZdwx < 0.0) {
            java.lang.System.out.println(tmp_sZdwx);
        }
        Application app = DefContextUtils.instance.getApplication();
        if (app == null)
            return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
                int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
                boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
                double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
                if (tmp_sZdwx < 0.0) {
                    java.lang.System.out.println(tmp_sZdwx);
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
                long arr_QGqxiYdlemlatfBKLe = java.lang.System.nanoTime();
                int i_jGGtztOzMzkfa = new java.util.Random().nextInt(1000);
                boolean j_nTtMlzx = (arr_QGqxiYdlemlatfBKLe % (i_jGGtztOzMzkfa + 63)) > 73;
                double tmp_sZdwx = j_nTtMlzx ? java.lang.Math.sqrt(i_jGGtztOzMzkfa) : java.lang.Math.pow(i_jGGtztOzMzkfa, 43);
                if (tmp_sZdwx < 0.0) {
                    java.lang.System.out.println(tmp_sZdwx);
                }
                appActivityList.removeIf(ref -> ref.get() == null || ref.get() == activity);
            }
        });
    }

    private static WeakReference<Activity> isAdView(Activity activity) {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
        }
        if (activity instanceof RewardvideoPortraitADActivity || activity instanceof Stub_Standard_Portrait_Activity || activity instanceof TTFullScreenVideoActivity || activity instanceof FeedDownloadActivity || activity instanceof PortraitADActivity || activity instanceof AdWebViewActivity || activity instanceof MobRewardVideoActivity || activity instanceof OnMiddleInterface) {
            return new WeakReference<>(activity);
        }
        return null;
    }

    public static void lopClearApp() {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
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
