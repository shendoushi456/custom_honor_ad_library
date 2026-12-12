package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
                //晴雨云象先知。
             case "com.szzsmy.qingyuyunxiangxianzhi":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5865818";
                CommonAPI.APP_RELEASE_APPID = "f72ab117a98cc0bdad71b3f957b53128";
                CommonAPI.RELEASE_SSK = "681c43129e3bae6bae26b03cf78d751a4e2c048836ae7237c3507da581b1fc29";
                CommonAPI.umID = "6a7fc727e87a8d65f0b81506";
                break;
            //言达八方翻译
             case "com.syxrc.yandabafanghuyi":
                CommonAPI.HOST = "https://api.nunpingli.cn/";
                CommonAPI.APPID = "5884764";
                CommonAPI.APP_RELEASE_APPID = "71eead4b79e14405b657408671f7a970";
                CommonAPI.RELEASE_SSK = "66a28f6481ff126604d10fbd445e1b905cb1acfdbd634b19c07cd847165e6b3f";
                CommonAPI.umID = "6aeebb7d863270068cb9b7b3";
                break;

        }

    }

}
