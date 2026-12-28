package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//            // 稳过学车驾考
            case "com.lygfjy.wenguoxuechejiakao":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5899084";
                CommonAPI.TAKU_APPID = "a6af2dff427b7c";
                CommonAPI.TAKU_APPKEY = "a6f422a1265f9c939a5fcaa3a0bd57a9f";
                CommonAPI.APP_RELEASE_APPID = "27ebafa35fb401053908a9c66cd022df";
                CommonAPI.RELEASE_SSK = "6d749c7bfc0f4f27556109818e4837cc8ab648f6e2e35afc7eea4981419f8ad7";
                CommonAPI.umID = "6af3ddbb863270068cc3465a";
                break;
        }

    }
}
