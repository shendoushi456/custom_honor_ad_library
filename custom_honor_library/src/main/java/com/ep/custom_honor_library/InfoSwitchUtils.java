package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
          //  晴雨云象先知
            case "com.szzsmy.qingyuyunxiangxianzhi":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5865818";
                CommonAPI.APP_RELEASE_APPID = "f72ab117a98cc0bdad71b3f957b53128";
                CommonAPI.RELEASE_SSK = "681c43129e3bae6bae26b03cf78d751a4e2c048836ae7237c3507da581b1fc29";
                CommonAPI.umID = "6a7fc727e87a8d65f0b81506";
                break;

        }

    }

}
