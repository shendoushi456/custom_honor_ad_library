//package com.ep.custom_honor_library.tobid;
//
//import android.app.Activity;
//import android.text.TextUtils;
//import android.util.Log;
//import android.view.View;
//import android.view.ViewGroup;
//
//import com.blankj.utilcode.util.ScreenUtils;
//import com.bytedance.sdk.openadsdk.mediation.manager.MediationAdEcpmInfo;
//import com.bytedance.sdk.openadsdk.mediation.manager.MediationSplashManager;
//import com.ep.custom_honor_library.gm.SuperAdClazz;
//import com.ep.custom_honor_library.utils.CommonSpUtils;
//import com.ep.custom_honor_library.utils.CustomLogUtils;
//import com.windmill.sdk.WMConstants;
//import com.windmill.sdk.WindMillError;
//import com.windmill.sdk.models.AdInfo;
//import com.windmill.sdk.splash.WMSplashAd;
//import com.windmill.sdk.splash.WMSplashAdListener;
//import com.windmill.sdk.splash.WMSplashAdRequest;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class SigMobMediaSplashAd extends SuperAdClazz {
//
//    public static final String TAG = "AD_LOG_SigMobMediaSplashAd";
//    private OnShowStatusListener mOnShowStatusListener;
//    private WMSplashAd mWindSplashAD;
//    // 指定请求的代码位 id；为空时使用 AdChildBean.placement_id
//    private final String mPlacementId;
//    private double mEcpm = 0;
//
//    public SigMobMediaSplashAd() {
//        this(null);
//    }
//
//    /** 多 id 并行请求时，每个实例请求一个指定的代码位 */
//    public SigMobMediaSplashAd(String placementId) {
//        mPlacementId = placementId;
//    }
//
//    private static volatile SigMobMediaSplashAd instance;
//
//    public static SigMobMediaSplashAd getInstance() {
//        if (instance == null) {
//            synchronized (SigMobMediaSplashAd.class) {
//                if (instance == null) {
//                    instance = new SigMobMediaSplashAd();
//                }
//            }
//        }
//        return instance;
//    }
//
//
//
//    @Override
//    public void loadAd(OnloadStatusListener onloadStatusListener) {
//        Log.i(TAG,"开始load 开屏SigMob（）");
//        if (getAdInfo()==null){
//            CustomLogUtils.e("loadAd===getAdInfo == null  please setAdInfo", CommonSpUtils.AD_LOG,null);
//            return;
//        }
//
//        Log.i(TAG,"开屏广告开始load（）");
//
////
//        Map<String, Object> options = new HashMap<>();
//        options.put(WMConstants.AD_WIDTH, ScreenUtils.getScreenWidth());//单位px
//        options.put(WMConstants.AD_HEIGHT,ScreenUtils.getScreenHeight());//单位px
//        String placementId = mPlacementId != null ? mPlacementId : getAdInfo().getPlacement_id();
//        WMSplashAdRequest adRequest = new WMSplashAdRequest(placementId, "", options);
//        adRequest.setDisableAutoHideAd(true); //广告结束，广告内容是否自动隐藏.默认是false
//        mWindSplashAD = new WMSplashAd(getControlBean().getWrContext().get(), adRequest);
//        mWindSplashAD.setSplashAdListener(new WMSplashAdListener() {
//            @Override
//            public void onSplashAdFailToPresent(WindMillError windMillError, String s) {
//                // 广告展示失败
//                Log.d(TAG,"SigMob 开屏广告 onSplashAdFailToPresent");
////                callLoadFail();
////                mAdStatus.setReady(false);
//                CustomLogUtils.i("onSplashRenderFail");
//                isHasReady = false;
//                if (onloadStatusListener!=null){
//                    onloadStatusListener.loadFail();
//                }
//            }
//
//            @Override
//            public void onSplashAdSuccessPresent(AdInfo adInfo) {
//                // 广告展示成功
//                Log.d(TAG,"SIgMob 开屏广告展示成功 onSplashAdSuccessPresent");
////                callAdShow(NAdBeanCreator.createSigMobNATAdInfo(adInfo));
////                splashAdAutoSkip();
//                createNATAdInfo(adInfo,getAdInfo());
//
//                if(mOnShowStatusListener != null){
//                    mOnShowStatusListener.showAdSuccess();
//                }
//
//            }
//
//            @Override
//            public void onSplashAdSuccessLoad(String placementId) {
//                // Splash load 成功。若使用 loadAdOnly()，可在这里调用 showAd()
//                Log.d(TAG,"SigMob 开屏广告 onSplashAdSuccessLoad");
////                mAdStatus.setReady(true);
////                callLoadSuccess();
//                Log.d(TAG,"SigMob 开屏广告加载成功 onSplashAdSuccessLoad");
//                List<AdInfo> adInfoList = mWindSplashAD.checkValidAdCaches();
//                if (adInfoList != null && !adInfoList.isEmpty()) {
//                    AdInfo adInfo = adInfoList.get(0);
//                    if (adInfo != null) {
//                        try {
//                            String ecpm = adInfo.geteCPM();
//                            if (!TextUtils.isEmpty(ecpm)) {
//                                // 开发者填写的预估eCPM，单位分。用于计算预估收益
//                                mEcpm = Double.parseDouble(ecpm);
//                            }
//                        } catch (Exception e) {
//                            mEcpm = 0;
//                        }
//                    }
//                }
//
//                isHasReady = true;
//                if (onloadStatusListener!=null){
//                    onloadStatusListener.loadSuccess();
//                }
//            }
//
//            @Override
//            public void onSplashAdFailToLoad(WindMillError error, String placementId) {
//                // load 失败，建议直接跳转首页
//                Log.d(TAG,"SigMob 开屏广告 onSplashAdFailToLoad"+error.getMessage()+"---"+error.getErrorCode());
////        callLoadFail();
////        mAdStatus.setReady(false);
//                isHasReady = false;
//                if (onloadStatusListener!=null){
//                    onloadStatusListener.loadFail();
//                }
//            }
//
//            @Override
//            public void onSplashAdClicked(AdInfo adInfo) {
//                // 广告点击
//                Log.d(TAG,"SigMob 开屏广告点击 onSplashAdClicked");
//                //callAdClicked(NAdBeanCreator.createSigMobNATAdInfo(adInfo));
//            }
//
//            @Override
//            public void onSplashClosed(AdInfo adInfo) {
//                // 广告关闭，释放资源
//                //callAdClose();
//                Log.d(TAG,"SigMob 开屏广告 onSplashClosed");
//            }
//        });
//        mWindSplashAD.loadAdOnly();
//    }
//
//    @Override
//    public void showAd(OnShowStatusListener onShowStatusListener) {
//        if (getAdInfo() == null){
//            isHasReady = false;
//            return;
//        }
//
//        mOnShowStatusListener = onShowStatusListener;
//
//        CustomLogUtils.i("开始展示开屏广告"+isHasReadAd());
//        ViewGroup mViewGroup = getControlBean().getWrViewGroup().get();
//        if (isHasReadAd() && mWindSplashAD != null && mViewGroup!=null){
//            Log.i(TAG,"TaKu ====SPlash ==当前展示的拿到的Ecpm值===="+getEcpm());
//
//            Log.i(TAG,"开始Show（）");
//            mViewGroup.removeAllViews();
//            mViewGroup.setVisibility(View.VISIBLE);
//            mWindSplashAD.showAd(mViewGroup);
//            isHasReady = false;
//        }
//    }
//
//    @Override
//    public boolean isHasReadAd() {
//        return  mWindSplashAD!=null && mWindSplashAD.isReady();
//    }
//
//    @Override
//    public double getEcpm() {
//        Log.d(TAG,"当前sigmob splash 获取的ecpm>> "+mEcpm);
//        return mEcpm;
//    }
//
//    @Override
//    public void destroy() {
//        if (mWindSplashAD != null){
//            mWindSplashAD.destroy();
//            mWindSplashAD = null;
//        }
//        isHasReady = false;
//    }
//}
