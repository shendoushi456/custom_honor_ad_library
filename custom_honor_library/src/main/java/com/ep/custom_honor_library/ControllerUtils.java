package com.ep.custom_honor_library;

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
import com.ep.custom_honor_library.adlp.AdPlatform;
import com.ep.custom_honor_library.http.OnMiddleInterface;
import com.ep.custom_honor_library.sdk.GmSdkUtils;
import com.ep.custom_honor_library.sdk.JuliangSDKUtils;
import com.ep.custom_honor_library.utils.CommonSpUtils;
import com.ep.custom_honor_library.utils.DefContextUtils;
import com.kwad.sdk.api.proxy.app.AdWebViewActivity;
import com.kwad.sdk.api.proxy.app.FeedDownloadActivity;
import com.meituan.android.walle.WalleChannelReader;
import com.qq.e.ads.PortraitADActivity;
import com.qq.e.ads.RewardvideoPortraitADActivity;
import com.tencent.mmkv.MMKV;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;

/** 保留 SDK 初始化顺序及原生窗口清理，策略和统计由现有 Flutter 插件接管。 */
public final class ControllerUtils {
    private ControllerUtils() {}

    private static final ArrayList<WeakReference<Activity>> appActivityList = new ArrayList<>();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void initDef(Application application) {
        mainHandler.post(() -> {
            MMKV.initialize(application);
            DefContextUtils.instance.setAppContext(application);
            CommonAPI.switchLog = CommonSpUtils.getSpLogStatus();
            CommonAPI.VERSION = getVersionName(application);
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
        JuliangSDKUtils.initJuliangSKD();
        GmSdkUtils.initSDK();
    }

    private static void initActivityListener() {
        Application app = DefContextUtils.instance.getApplication();
        if (app == null) return;
        app.registerActivityLifecycleCallbacks(
                new Application.ActivityLifecycleCallbacks() {

                    @Override
                    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                        WeakReference<Activity> adView = isAdView(activity);
                        if (adView!=null){
                            appActivityList.add(adView);
                        }
                    }

                    @Override public void onActivityStarted(Activity activity) {}
                    @Override public void onActivityResumed(Activity activity) {}
                    @Override public void onActivityPaused(Activity activity) {}
                    @Override public void onActivityStopped(Activity activity) {}
                    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

                    @Override
                    public void onActivityDestroyed(Activity activity) {
                        appActivityList.removeIf(ref -> ref.get() == null || ref.get() == activity);
                    }
                }
        );
    }

    private static WeakReference<Activity> isAdView(Activity activity) {
        if (activity instanceof RewardvideoPortraitADActivity
                || activity instanceof Stub_Standard_Portrait_Activity
                || activity instanceof TTFullScreenVideoActivity
                || activity instanceof FeedDownloadActivity
                || activity instanceof PortraitADActivity
                || activity instanceof AdWebViewActivity
                || activity instanceof MobRewardVideoActivity
                || activity instanceof OnMiddleInterface) {
            return new WeakReference<>(activity);
        }
        return null;
    }

    public static void lopClearApp() {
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
