package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//
            //晓辰天气
            case "com.shefive.xiaochengtianqi":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5933628";
                CommonAPI.APP_RELEASE_APPID = "a20b90622d3f58990c717a0380e4db1e";
                CommonAPI.RELEASE_SSK = "0e25bfa20537718f855018acd4b28993d59f014d97a29cb0314a8a6c8f1f7095";
                CommonAPI.umID = "6b067d3f863270068cdebb6b";
                break;

            //锐帧相机
            case "com.shefive.ruizhengxiangji":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5933629";
                CommonAPI.APP_RELEASE_APPID = "1990888ccbc05d91a989c6d8316d1cc9";
                CommonAPI.RELEASE_SSK = "8ba9a4d2ded8699d298ee9f793218ad1af43b23ab00b15f7370e772dab6a4fcf";
                CommonAPI.umID = "6b067d136545637cd6849c62";
                break;





        }

    }

}
