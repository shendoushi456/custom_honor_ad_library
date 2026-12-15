package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        // HOST / APPID / APP_RELEASE_APPID / RELEASE_SSK / umID 已统一放到根项目 config.gradle 的 appConfig 中，
        // 经 BuildConfig 注入 CommonAPI，此处不再按包名硬编码覆盖。
//        switch (info){
//            //绘笔生画
//            case "com.szzsmy.huibishenghua":
//                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
//                CommonAPI.APPID = "5865817";
//                CommonAPI.APP_RELEASE_APPID = "3d0e2f947e5aae44229deef23cae3d1e";
//                CommonAPI.RELEASE_SSK = "40404541674f97236e68618c0d6830347858b1d1c070984948f230f557945569";
//                CommonAPI.umID = "6a89185b934d206f58622594";
//                break;
//             case "com.dgyzx.jianyingzhinengsao":
//                CommonAPI.HOST = "https://api.fumanban.cn/";
//                CommonAPI.APPID = "5893813";
//                CommonAPI.APP_RELEASE_APPID = "af30ccfbbd9e3a0ab8127ddadd805620";
//                CommonAPI.RELEASE_SSK = "9c9ccd1f06800b04692a88556cac861014e1e101a1412ccc742f1ca5c03014d7";
//                CommonAPI.umID = "6af2881e863270068cbfb63f";
//                break;
//        }

    }

}
