package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            //译语翻译通
            case "com.syxqd.yuyifanyitong":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5897300";
                CommonAPI.APP_RELEASE_APPID = "f0f7e135e2cf39500c279ae18656067f";
                CommonAPI.RELEASE_SSK = "055d6e47b4a95c19f6bf26cb3e1531eb594a56005d5553d1fde854fcd4cffa91";
                CommonAPI.umID = "6af16c6e863270068cbd8116";
                break;
        }

    }

}
