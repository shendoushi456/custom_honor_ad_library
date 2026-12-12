package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            case "com.gzyf.wenxutianqi":
                CommonAPI.HOST = "https://api.nunpingli.cn/";
                CommonAPI.APPID = "5884192";
                CommonAPI.TAKU_APPID = "a6af1285c4466d";
                CommonAPI.TAKU_APPKEY = "ac7becea703d063a555342737d5410849";
                CommonAPI.APP_RELEASE_APPID = "2db07f3089d4a9c8c0e116d26c1e2f85";
                CommonAPI.RELEASE_SSK = "d3db283a3130884dcdded79ad58490b7b31035f2b2f8c393632dfb6b8882b325";
                CommonAPI.umID = "6ad1ca1b6545637cd61474dd";
                break;

        // 晴途参谋 taku"
            case "com.gzqy.qingtuxiangdao":
                CommonAPI.HOST = "https://api.longqinrui.cn/";
                CommonAPI.APPID = "5823060";
                CommonAPI.TAKU_APPID = "a6b0d16f98e526";
                CommonAPI.TAKU_APPKEY = "af4e5909aaa6fa2436aaf33a755b036e6";
                CommonAPI.APP_RELEASE_APPID = "6d5c94b0cc185e719e40e44399793df5";
                CommonAPI.RELEASE_SSK = "1ce6cc55b83fb6800893ad66ecb93f12cd9d71d21e39512fe7cc6ee9e3357295";
                CommonAPI.umID = "6a165d576f259537c7af102c";
                break;



        }

    }



}
