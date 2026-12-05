package com.ep.custom_honor_library.gm;

import android.text.TextUtils;
import android.util.Log;

import com.anythink.core.api.ATAdInfo;
import com.bytedance.sdk.openadsdk.mediation.manager.MediationAdEcpmInfo;
import com.ep.custom_honor_library.adlp.MarkEventTJ;
import com.ep.custom_honor_library.bean.AdBean;
import com.ep.custom_honor_library.bean.ControlAdBean;
import com.ep.custom_honor_library.bean.EventTJBean;
//import com.windmill.sdk.models.AdInfo;

import java.util.UUID;

public abstract class SuperAdClazz {

    public boolean isHasReady = false;
    private AdBean.AdChildBean adChildBean;
    private ControlAdBean controlAdBean;
    private String adType;
    public abstract void loadAd(OnloadStatusListener onloadStatusListener);

    public abstract void showAd(OnShowStatusListener onShowStatusListener);
    public abstract boolean isHasReadAd();

    /** 当前已加载广告的 ecpm，供多 id 并行请求时择优；子类按需覆盖 */
    public double getEcpm(){
        return 0;
    }

    /** 释放广告资源，多 id 择优后用于销毁落选广告；子类按需覆盖 */
    public void destroy(){
    }

    public SuperAdClazz setAdInfo(AdBean.AdChildBean adChildBean){
      this.adChildBean = adChildBean;
        return this;
    }

    public AdBean.AdChildBean getAdInfo(){
        return adChildBean;
    }

    public ControlAdBean getControlBean(){
        return controlAdBean;
    }

    public SuperAdClazz setControlBean(ControlAdBean controlAdBean){
         this.controlAdBean =controlAdBean;
         return this;
    }


   //gm
    public static EventTJBean createNATAdInfo(MediationAdEcpmInfo mediationAdEcpm,AdBean.AdChildBean adChildBean){
        EventTJBean natAdInfo;
        if (mediationAdEcpm != null) {
            String ecpm = mediationAdEcpm.getEcpm();
            Log.d("NAdBeanFactory","ecpm值>> "+ecpm);
            if(TextUtils.isEmpty(ecpm)){
                ecpm = "0";
            }
            String sdkName = mediationAdEcpm.getSdkName();
            if(TextUtils.isEmpty(sdkName)){
                sdkName = "sdkname";
            }
            String slotId = mediationAdEcpm.getSlotId();
            if(TextUtils.isEmpty(slotId)){
                slotId = "01";
            }
            natAdInfo = new EventTJBean(sdkName, slotId, Double.parseDouble(ecpm)/100+"",mediationAdEcpm.getReqBiddingType());
        } else {
            natAdInfo = new EventTJBean("","","",0);
        }

        final String uuid = UUID.randomUUID().toString();
        MarkEventTJ.onAdShowRequest(uuid,adChildBean.getAllName(),natAdInfo);
        return natAdInfo;
    }

    //TAKU
    public static EventTJBean createNATAdInfo(ATAdInfo mATAdInfo, AdBean.AdChildBean adChildBean){
        EventTJBean natAdInfo;
        if (mATAdInfo != null) {
            // String getSdkName() 获取SDK名称
            //getCustomSdkName() 获取自定义ADN名称
            // String getSlotId()  获取代码位ID
            // String getEcpm()  获取价格 单位是分
            // String getRitType() 获取代码位类型
            // int getReqBiddingType() 获取bidding类型
            // String getErrorMsg() 获取错误信息
            // String getRequestId() 获取请求唯一标识 广告对应的request_id,目前只有穿山甲和mintegral才有，其余返回为空
            String ecpm = String.valueOf(mATAdInfo.getEcpm());
            Log.d("NAdBeanFactory","ecpm值>> "+ecpm);
            if(TextUtils.isEmpty(ecpm)){
                ecpm = "0";
            }
            String sdkName = mATAdInfo.getNetworkName();
            if(TextUtils.isEmpty(sdkName)){
                sdkName = "sdkname";
            }
            String slotId = mATAdInfo.getNetworkPlacementId();
            if(TextUtils.isEmpty(slotId)){
                slotId = "111111";
            }
            // Log.d("AD_LOG_TAKU_NAdBeanFactory","平台》〉"+mATAdInfo.getNetworkFirmId()+" placementId>> "+slotId+" ecpm值>> "+ecpm + "单位》〉"+mATAdInfo.getCurrency() + "竞价类型》〉"+mATAdInfo.getBidType());
            natAdInfo = new EventTJBean(sdkName, slotId, ecpm,mATAdInfo.getBidType());
        } else {
            natAdInfo = new EventTJBean("","","",0);
        }
        final String uuid = UUID.randomUUID().toString();
        Log.d("AD_LOG","TAKU 上报 广告展示的uuid >>"+uuid);
        MarkEventTJ.onAdShowRequest(uuid,adChildBean.getAllName(),natAdInfo);
        return natAdInfo;
    }

    //SigMob SDK
//    public static EventTJBean createNATAdInfo(AdInfo adInfo,AdBean.AdChildBean adChildBean){
//        EventTJBean natAdInfo;
//        if (adInfo != null) {
//            // String getSdkName() 获取SDK名称
//            //getCustomSdkName() 获取自定义ADN名称
//            // String getSlotId()  获取代码位ID
//            // String getEcpm()  获取价格 单位是分
//            // String getRitType() 获取代码位类型
//            // int getReqBiddingType() 获取bidding类型
//            // String getErrorMsg() 获取错误信息
//            // String getRequestId() 获取请求唯一标识 广告对应的request_id,目前只有穿山甲和mintegral才有，其余返回为空
//            String ecpm = adInfo.geteCPM();
//            Log.d("NAdBeanFactory","ecpm值>> "+ecpm);
//            if(TextUtils.isEmpty(ecpm)){
//                ecpm = "0";
//            }
//            String sdkName = adInfo.getNetworkName();
//            if(TextUtils.isEmpty(sdkName)){
//                sdkName = "sdkname";
//            }
//            String slotId = adInfo.getPlacementId();
//            if(TextUtils.isEmpty(slotId)){
//                slotId = "111111";
//            }
//            natAdInfo = new EventTJBean(sdkName, slotId, Double.parseDouble(ecpm)/100+"",adInfo.getAdType());
//        } else {
//            natAdInfo = new EventTJBean("","","",0);
//        }
//
//        final String uuid = UUID.randomUUID().toString();
//        MarkEventTJ.onAdShowRequest(uuid,adChildBean.getAllName(),natAdInfo);
//        return natAdInfo;
//    }

    public interface OnShowStatusListener{
        void showAdSuccess();
        void showAdFail();
    }


    public interface OnloadStatusListener{
        void loadSuccess();
        void loadFail();
    }

}
