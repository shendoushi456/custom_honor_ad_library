package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            // 慧语知翻译		 taku"
            case "com.sheetf.huiyuzhifanyi":
                CommonAPI.HOST = "https://api.csxqkj1.top/";
                CommonAPI.APPID = "";
                CommonAPI.TAKU_APPID = "a6b2cbf70a6b4f";
                CommonAPI.TAKU_APPKEY = "a63877731b89812e2de4ed23ccc102430";
                CommonAPI.APP_RELEASE_APPID = "7ef20842cf821653adf54b33f3317c45";
                CommonAPI.RELEASE_SSK = "69289d6a1cfc524acf82511a3d2b353919a050c5bcd7309f0f6f465a8491342b";
                CommonAPI.umID = "6b35ca76c804471b76df3c5e";
                break;

            // 光芳色影相机	 taku"
            case "com.sheetf.guangfangseyingxiangji":
                CommonAPI.HOST = "https://api.csxqkj1.top/";
                CommonAPI.APPID = "";
                CommonAPI.TAKU_APPID = "a6b2cbf7219123";
                CommonAPI.TAKU_APPKEY = "ad0ba2b4819d0e24184c09735a73cf6ac";
                CommonAPI.APP_RELEASE_APPID = "1b5825152837a4932c8345c27197b2c4";
                CommonAPI.RELEASE_SSK = "2e42ba7af26a58b7e554a9908bf708bb5328367b124f339f50999852034c588a";
                CommonAPI.umID = "6b35cbbf6705f523266e9bd9";
                break;

        }

    }



}
