package com.ep.custom_honor_library.adlp;

import android.os.Handler;
import android.os.Looper;

import androidx.arch.core.internal.SafeIterableMap;

import com.ep.custom_honor_library.CommonAPI;
import com.ep.custom_honor_library.ControllerUtils;
import com.ep.custom_honor_library.bean.AdBean;
import com.ep.custom_honor_library.bean.ControlAdBean;
import com.ep.custom_honor_library.gm.SuperAdClazz;
import com.ep.custom_honor_library.taku.XinTaKuInterstitial;
import com.ep.custom_honor_library.taku.XinTaKuSplashAd;
import com.ep.custom_honor_library.utils.DefAPIUtils;
import com.ep.custom_honor_library.utils.CommonSpUtils;
import com.ep.custom_honor_library.utils.CustomLogUtils;
import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class AdController {


    public static Handler handler = new Handler(Looper.getMainLooper());
    // 多 id 择优后落选且仍可用的广告缓存，key 为 "聚合类型_id"，下次展示时直接复用
    private final Map<String, SuperAdClazz> mAdCache = new HashMap<>();
    // 多聚合 id 并行请求的超时时间：3 秒
//    private static final long MULTI_ID_TIMEOUT_MS = 3000L;
    private static AdController instance;
    public  static AdController getAdControllerInstance(){
        if (instance == null){
            synchronized (AdController.class){
                if (instance == null){
                    instance = new AdController();
                }
            }
        }
        return instance;
    }


    public void intentAd(ControlAdBean controlAdBean){

        if (DefAPIUtils.cacheAdMap.isEmpty() || controlAdBean == null){
            return;
        }
        AdBean adChildBean = DefAPIUtils.cacheAdMap.get(controlAdBean.getAdSCreen());
        if (adChildBean == null){
            CustomLogUtils.e("adChildBean == null", CommonSpUtils.AD_LOG,null);
            return;
        }
        if (adChildBean.getAd_list_beans()!=null && !adChildBean.getAd_list_beans().isEmpty()){
            ArrayList<AdBean.AdChildBean> adListBeans = adChildBean.getAd_list_beans();
            int allAdSize = adListBeans.size();
            controlAdBean.setAdBean(adChildBean);
            getAdType(controlAdBean,controlAdBean.adIndex,allAdSize);
        }else {
            CustomLogUtils.e("当前场景无广告==="+controlAdBean.getAdSCreen(), CommonSpUtils.AD_LOG,null);
        }
    }



    private void getAdType(ControlAdBean controlAdBean,int currentSize,int allSize){
        CustomLogUtils.i("currentSize=="+currentSize);
        CustomLogUtils.i("allSize=="+allSize);

        if (currentSize>=allSize){
            ControllerUtils.lopClearApp();
            CustomLogUtils.i("当前广告场景结束");
            return;
        }

        AdBean.AdChildBean currentAdInfo = controlAdBean.getAdBean().getAd_list_beans().get(currentSize);

        // 1. 当前使用的聚合类型  2. 该聚合对应的 id 列表
        String adSource = getAdSource();
        Log.d("AD_LOG","广告聚合名字> "+adSource);
        List<String> idList = getIdList(adSource,currentAdInfo);

        // 配置了多个聚合 id 时，走多 id 并行请求，超时时间内取 ecpm 最高者展示
        if (idList.size() > 1){
            loadMultiIds(adSource,controlAdBean,currentAdInfo,currentSize,CommonAPI.MULTI_ADREQUEST_TIMEOUT * 1000L);
            return;
        }

        SuperAdClazz superAdClazz = null;
        switch (currentAdInfo.getType()){
            case CommonAPI.INTER_TYPE:
            case CommonAPI.FULL_TYPE:
            case CommonAPI.INTER_FULL_TYPE:
               // superAdClazz = GMFullAdView.getGMFullViewInstance().setAdInfo(currentAdInfo).setControlBean(controlAdBean);
               // superAdClazz = SigMobMediaInterstitial.getInstance().setAdInfo(currentAdInfo).setControlBean(controlAdBean);
               superAdClazz = XinTaKuInterstitial.getInstance().setAdInfo(currentAdInfo).setControlBean(controlAdBean);
                break;
            case CommonAPI.SPLASH_TYPE:
               // superAdClazz = GMSplashAdView.getGMSplashAdViewInstance().setAdInfo(currentAdInfo).setControlBean(controlAdBean);
               // superAdClazz = SigMobMediaSplashAd.getInstance().setAdInfo(currentAdInfo).setControlBean(controlAdBean);
                superAdClazz = XinTaKuSplashAd.getInstance().setAdInfo(currentAdInfo).setControlBean(controlAdBean);
                break;
        }

        if (superAdClazz == null){
            return;
        }


        SuperAdClazz finalSuperAdClazz = superAdClazz;
        if (superAdClazz.isHasReadAd()){
            showAdListener(controlAdBean,superAdClazz,currentSize);
            return;
        }

        superAdClazz.loadAd(new SuperAdClazz.OnloadStatusListener() {
            @Override
            public void loadSuccess() {
                showAdListener(controlAdBean,finalSuperAdClazz,currentSize);
            }

            @Override
            public void loadFail() {
                ControllerUtils.lopClearApp();
            }
        });
    }


    /** 当前使用的聚合类型，由服务端下发的 CONFIG_LIST_TYPE 决定，默认 sigmob */
    private String getAdSource(){
        switch (CommonAPI.CONFIG_LIST_TYPE){
            case "taku":
                return "taku";
            case "gm":
                return "gm";
            default:
                return "sigmob";
        }
    }

    /**
     * 按聚合类型取对应的 id 列表；列表为空时用单个 id 兜底，兼容旧配置
     */
    private List<String> getIdList(String adSource, AdBean.AdChildBean currentAdInfo){
        List<String> idList;
        String singleId;
        switch (adSource){
            case "taku":
                idList = currentAdInfo.getTakuIds();      // TODO AdChildBean 增加 takuIds 列表字段后接入
                singleId = currentAdInfo.getTaku_id();
                Log.d("AD_LOG","广告聚合taku_id> "+idList.size());
                break;
            case "gm":
                idList = null;      // TODO AdChildBean 增加 gmIds 列表字段后接入
                singleId = currentAdInfo.getGm_id();
                break;
            default:
                idList = currentAdInfo.getSigmobIds();
                singleId = currentAdInfo.getPlacement_id();
                break;
        }

        if (idList != null && !idList.isEmpty()){
            return idList;
        }
        List<String> result = new ArrayList<>();
        if (!TextUtils.isEmpty(singleId)){
            result.add(singleId);
        }
        return result;
    }

    /**
     * 广告对象工厂：聚合类型 × 广告类型 → 广告对象，每个实例请求一个指定的代码位 id
     * 以后新增聚合只需在这里加一个 case
     */
    private SuperAdClazz createAd(String adSource, String adType, String placementId){
        boolean isSplash = TextUtils.equals(adType, CommonAPI.SPLASH_TYPE);
        switch (adSource){
            case "gm":
                CustomLogUtils.e("聚合类型 gm 暂未接入多 id 请求");
                return null;
            case "taku":
                return isSplash ? new XinTaKuSplashAd(placementId) : new XinTaKuInterstitial(placementId);
            default:
              //  return isSplash ? new SigMobMediaSplashAd(placementId) : new SigMobMediaInterstitial(placementId);
                return isSplash ? new XinTaKuSplashAd(placementId) : new XinTaKuInterstitial(placementId);
        }
    }

    /**
     * 多聚合 id 并行请求，加载完成后按 ecpm 择优展示。
     * 广告对象只负责单个 id 的加载并提供 isReady()/getEcpm()，并发、计数、超时、择优都在这里处理。
     * 不感知具体聚合：由 adSource 决定用哪个广告对象，timeoutMs 为超时时间（毫秒）
     * 缓存复用：上次落选的广告保留在 mAdCache 中，本次仍 ready 的直接参与择优，不为它们重新请求
     */
    private void loadMultiIds(String adSource, ControlAdBean controlAdBean, AdBean.AdChildBean currentAdInfo, int currentSize, long timeoutMs){
        // key 为 adSource_id；参与择优的所有广告（含缓存复用的和本次新请求的）
        final Map<String, SuperAdClazz> adMap = new LinkedHashMap<>();
        // 本次需要重新请求的广告
        final List<SuperAdClazz> requestList = new ArrayList<>();

        // 1. 逐个 id 处理：有可用缓存则复用，否则创建新实例去请求
        for (String id : getIdList(adSource,currentAdInfo)){
            if (TextUtils.isEmpty(id)){
                continue;
            }
            String key = adSource + "_" + id;
            SuperAdClazz cached = mAdCache.get(key);
            if (cached != null && cached.isHasReadAd()){
                // 缓存仍可用：更新 controlBean（Activity 可能已变化）后直接参与择优
                CustomLogUtils.i("多 id 并行请求：复用缓存广告 " + key + " ecpm==" + cached.getEcpm());
                adMap.put(key,cached.setControlBean(controlAdBean));
                continue;
            }
            if (cached != null){
                // 缓存已失效，清理后重新请求
                CustomLogUtils.i("多 id 并行请求：缓存广告已失效，重新请求 " + key);
                cached.destroy();
                mAdCache.remove(key);
            }
            SuperAdClazz ad = createAd(adSource,currentAdInfo.getType(),id);
            if (ad == null){
                continue;
            }
            ad.setAdInfo(currentAdInfo).setControlBean(controlAdBean);
            adMap.put(key,ad);
            requestList.add(ad);
        }
        if (adMap.isEmpty()){
            CustomLogUtils.e("多 id 并行请求：聚合 " + adSource + " 没有可用的广告实例");
            ControllerUtils.lopClearApp();
            return;
        }

        // 全部来自缓存，无需请求，直接择优
        final int total = requestList.size();
        if (total == 0){
            pickBestAdAndResponse(adSource,adMap,controlAdBean,currentSize);
            return;
        }

        final AtomicInteger finishCount = new AtomicInteger(0);
        final AtomicBoolean hasResponded = new AtomicBoolean(false);

        // 超时任务：到时间后取当前已 ready 中 ecpm 最高者
        final Runnable timeoutTask = new Runnable() {
            @Override
            public void run() {
                if (hasResponded.compareAndSet(false,true)){
                    pickBestAdAndResponse(adSource,adMap,controlAdBean,currentSize);
                }
            }
        };
        handler.postDelayed(timeoutTask,timeoutMs);

        // 2. 并行请求；SDK 回调线程不确定，统一切回主线程择优
        for (SuperAdClazz ad : requestList){
            ad.loadAd(new SuperAdClazz.OnloadStatusListener() {
                @Override
                public void loadSuccess() {
                    onOneAdFinished();
                }

                @Override
                public void loadFail() {
                    onOneAdFinished();
                }

                private void onOneAdFinished(){
                    // 所有广告全部加载完毕，不用等超时
                    if (finishCount.incrementAndGet() == total){
                        handler.removeCallbacks(timeoutTask);
                        if (hasResponded.compareAndSet(false,true)){
                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    pickBestAdAndResponse(adSource,adMap,controlAdBean,currentSize);
                                }
                            });
                        }
                    }
                }
            });
        }
    }

    /**
     * 从已 ready 的广告中选择 ecpm 最高者展示；落选且仍 ready 的广告放入缓存供下次复用，未加载成功的直接销毁；
     * 一个都没有则按加载失败处理
     */
    private void pickBestAdAndResponse(String adSource, Map<String, SuperAdClazz> adMap, ControlAdBean controlAdBean, int currentSize){
        String bestKey = null;
        SuperAdClazz bestAd = null;
        double bestEcpm = -1;
        for (Map.Entry<String, SuperAdClazz> entry : adMap.entrySet()){
            SuperAdClazz ad = entry.getValue();
            if (ad.isHasReadAd()){
                double ecpm = ad.getEcpm();
                if (bestAd == null || ecpm > bestEcpm){
                    bestAd = ad;
                    bestKey = entry.getKey();
                    bestEcpm = ecpm;
                }
            }
        }
        CustomLogUtils.i("多 id 并行请求结束，聚合 " + adSource + " 共 " + adMap.size() + " 个，最高 ecpm==" + bestEcpm);

        for (Map.Entry<String, SuperAdClazz> entry : adMap.entrySet()){
            String key = entry.getKey();
            SuperAdClazz ad = entry.getValue();
            if (key.equals(bestKey)){
                // 胜出者即将展示，展示后不可再用，从缓存移除
                mAdCache.remove(key);
            } else if (ad.isHasReadAd()){
                // 落选但已加载成功：保留，下次复用
                mAdCache.put(key,ad);
            } else {
                // 未加载成功：销毁并移出缓存
                ad.destroy();
                mAdCache.remove(key);
            }
        }

        if (bestAd == null){
            ControllerUtils.lopClearApp();
            return;
        }
        showAdListener(controlAdBean,bestAd,currentSize);
    }


    private void showAdListener(ControlAdBean controlAdBean,SuperAdClazz superAdClazz,int currentSize){
        if (superAdClazz.isHasReadAd()){
            superAdClazz.showAd(new SuperAdClazz.OnShowStatusListener() {
                @Override
                public void showAdSuccess() {
                    CustomLogUtils.i("OnShowStatusListener");
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            int addSize = currentSize+1;
                            ControllerUtils.lopClearApp();
                            ControllerUtils.intentMiddleWindow(controlAdBean.getAdSCreen(),addSize);

                        }
                    },CommonAPI.AD_AUTO_CLOSE_TIME * 1000L);

                }

                @Override
                public void showAdFail() {


                }
            });
        }
    }











}
