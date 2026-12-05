//package com.ep.custom_honor_library.tobid;
//
//import android.app.Activity;
//import android.text.TextUtils;
//import android.util.Log;
//
//import com.ep.custom_honor_library.ControllerUtils;
//import com.ep.custom_honor_library.gm.SuperAdClazz;
//import com.ep.custom_honor_library.utils.CommonSpUtils;
//import com.ep.custom_honor_library.utils.CustomLogUtils;
//import com.windmill.sdk.WindMillError;
//import com.windmill.sdk.interstitial.WMInterstitialAd;
//import com.windmill.sdk.interstitial.WMInterstitialAdListener;
//import com.windmill.sdk.interstitial.WMInterstitialAdRequest;
//import com.windmill.sdk.models.AdInfo;
//
//import java.util.HashMap;
//import java.util.List;
//
//public class SigMobMediaInterstitial extends SuperAdClazz {
//
//    private static String TAG = "AD_LOG_SIGMOB_LOG";
//    private static volatile SigMobMediaInterstitial instance;
//    private WMInterstitialAd mInterstitialAd;//全局对象
//    private OnShowStatusListener mOnShowStatusListener;
//    // 指定请求的代码位 id；为空时使用 AdChildBean.placement_id
//    private final String mPlacementId;
//    private double mEcpm = 0;
//
//    public SigMobMediaInterstitial(){
//        this(null);
//    }
//
//    /** 多 id 并行请求时，每个实例请求一个指定的代码位 */
//    public SigMobMediaInterstitial(String placementId){
//        mPlacementId = placementId;
//    }
//
//    public static SigMobMediaInterstitial getInstance(){
//        if (instance == null) {
//            synchronized (SigMobMediaInterstitial.class) {
//                if (instance == null) {
//                    instance = new SigMobMediaInterstitial();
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
//        if (getAdInfo()==null){
//            CustomLogUtils.e("loadAd===getAdInfo == null  please setAdInfo", CommonSpUtils.AD_LOG,null);
//            return;
//        }
//
//
//        String placementId = mPlacementId != null ? mPlacementId : getAdInfo().getPlacement_id();
//        Log.i(TAG," mInterstitialAd ==null 创建新的 mInterstitialAd");
//        mInterstitialAd = new WMInterstitialAd(getControlBean().getWrContext().get(), new WMInterstitialAdRequest(placementId, "", new HashMap<>()));
//        mInterstitialAd.setInterstitialAdListener(new WMInterstitialAdListener() {
//            @Override
//            public void onInterstitialAdLoadSuccess(String placementId) {
//                Log.i(TAG,"广告请求成功 ！！onInterstitialAdLoadSuccess===mInterstitialAd.isReady()===="+mInterstitialAd.isReady());
//
//                //查询当前广告位的所有缓存信息的AdInfo对象、在广告加载成功后调用。
//                List<AdInfo> adInfos = mInterstitialAd.checkValidAdCaches();
//                if (adInfos != null && !adInfos.isEmpty()) {
//                    AdInfo adInfo = adInfos.get(0);
//                    if (adInfo != null) {
//                        try {
//                            String ecpm = adInfo.geteCPM();
//                            if (!TextUtils.isEmpty(ecpm)) {
//                                // 填写的预估eCPM，单位分。用于计算预估收益
//                                mEcpm = Double.parseDouble(ecpm);
//                            }
//                        } catch (Exception e) {
//                            mEcpm = 0;
//                        }
//                    }
//                }
//
//                ControllerUtils.isHasShowAd = true;
//                CustomLogUtils.i("插屏广告加载成功！===="+mInterstitialAd.isReady());
//                isHasReady = true;
//                if (onloadStatusListener!=null){
//                    onloadStatusListener.loadSuccess();
//                }
//            }
//
//            @Override
//            public void onInterstitialAdLoadError(WindMillError error, String placementId) {
//                Log.e(TAG,"onInterstitialAdLoadError"+error.getMessage()+"=="+error.getErrorCode()+"---placementId---"+placementId);
////                callLoadFail();
////                mAdStatus.setReady(false);
//                CustomLogUtils.e("插屏广告加载失败！！"+placementId,CommonSpUtils.AD_LOG,null);
//                isHasReady = false;
//                if (onloadStatusListener!=null){
//                    onloadStatusListener.loadFail();
//                }
//            }
//
//            @Override
//            public void onInterstitialAdPlayStart(AdInfo adInfo) {
//                Log.d(TAG,"SIgMob 广告展示成功 onInterstitialAdPlayStart");
//           //     callAdShow(NAdBeanCreator.createSigMobNATAdInfo(adInfo));
////                interOrFullAdAutoClose();
//                createNATAdInfo(adInfo,getAdInfo());
//                 if (mOnShowStatusListener!=null){
//                     mOnShowStatusListener.showAdSuccess();
//                    }
//            }
//
//            @Override
//            public void onInterstitialAdPlayError(WindMillError windMillError, String s) {
//                Log.d(TAG,"onInterstitialAdPlayError");
////                callLoadFail();
//                isHasReady = false;
//                if (onloadStatusListener!=null){
//                    onloadStatusListener.loadFail();
//                }
//            }
//
//            @Override
//            public void onInterstitialAdPlayEnd(AdInfo adInfo) {
//
//            }
//
//            @Override
//            public void onInterstitialAdClicked(AdInfo adInfo) {
//                Log.d(TAG,"点击广告 onInterstitialAdClicked");
//            }
//
//            @Override
//            public void onInterstitialAdClosed(AdInfo adInfo) {
//                Log.d(TAG,"onInterstitialAdClosed");
//            }
//        });
//        Log.i(TAG," 开始 mInterstitialAd.loadAd(); mInterstitialAd=="+mInterstitialAd.toString());
//        mInterstitialAd.loadAd();
//
//
//    }
//
//    @Override
//    public void showAd(OnShowStatusListener onShowStatusListener) {
//        if (getAdInfo()==null){
//            CustomLogUtils.e("showAd===getAdInfo == null  please setAdInfo", CommonSpUtils.AD_LOG,null);
//            isHasReady = false;
//            return;
//        }
//        if (mInterstitialAd==null){
//            Log.i(TAG,"SigMob mInterstitialAd==null");
//            return;
//        }
//        mOnShowStatusListener = onShowStatusListener;
//        Log.i(TAG,"SigMob mInterstitialAd=isReady=="+isHasReadAd());
//        if (isHasReadAd()){
//            Log.i(TAG,"SigMob mInterstitialAd= 调用show()开始 展示广告mInterstitialAd=="+mInterstitialAd.toString()+ "======当前展示的拿到的Ecpm值===="+getEcpm());
//            mInterstitialAd.showAd(getControlBean().getWrContext().get(), new HashMap<>());
//        }
//
//        isHasReady = false;
//    }
//
//    @Override
//    public boolean isHasReadAd()  {
//        return mInterstitialAd!=null && mInterstitialAd.isReady();
//    }
//
//    @Override
//    public double getEcpm() {
//        Log.d(TAG,"当前sigmob inter 获取的ecpm>> "+mEcpm);
//        return mEcpm;
//    }
//
//    @Override
//    public void destroy() {
//        if (mInterstitialAd != null){
//            mInterstitialAd.destroy();
//            mInterstitialAd = null;
//        }
//        isHasReady = false;
//    }
//}
