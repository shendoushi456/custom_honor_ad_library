package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//            // 文镜扫描精灵	taku
            case "com.szqj.wenjingsaomiaojingling":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5879120";
                CommonAPI.TAKU_APPID = "a6af5989962b20";
                CommonAPI.TAKU_APPKEY = "a3bc55d1c2a771ebad2ce108fc50c3eb4";
                CommonAPI.APP_RELEASE_APPID = "9b3393365e6d334c8db960fedeee559e";
                CommonAPI.RELEASE_SSK = "de254b2e29a1673f27070b1d4df0f397f3e3049465de3b78bca438f983d3a0e9";
                CommonAPI.umID = "6ab3c972d5481f0b42fa6749";
                break;

        }

    }



}
