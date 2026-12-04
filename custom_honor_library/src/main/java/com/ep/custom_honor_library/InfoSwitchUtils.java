package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            // 绘艺小筑家 taku
            case "com.hbjdn.huiyixiaozhujia":
                CommonAPI.HOST = "https://api.zhangningjiang1.top/";
                CommonAPI.APPID = "5851496";
                CommonAPI.TAKU_APPID = "a6b07f1459bfc3";
                CommonAPI.TAKU_APPKEY = "a4178e0648dfdeaf5d9622cc7df367e91";
                CommonAPI.APP_RELEASE_APPID = "d814f83de915f45dde5a057bdfdb3778";
                CommonAPI.RELEASE_SSK = "fe1a0d4f29e884ddee10a4fb27a8dc477c123e423038e5cf68edf6c50f5ba013";
                CommonAPI.umID = "6a548a29cbfa69595175f84b";
                break;

            // 云小伴天气 taku"
            case "com.mxyk.yunxiaobantianqi":
                CommonAPI.HOST = "https://api.hejvnpeef.site/";
                CommonAPI.APPID = "5941064";
                CommonAPI.TAKU_APPID = "a6b0fd77a4e29d";
                CommonAPI.TAKU_APPKEY = "a6f306f6ae76cde10e2022b4a27f545a4";
                CommonAPI.APP_RELEASE_APPID = "ebf33e97927996437f6a87a9e3dc6078";
                CommonAPI.RELEASE_SSK = "5753e8eb892d3d1ebf809a99426a04e2b165492784a3abc288892f7e611a6b52";
                CommonAPI.umID = "6b122b9fa0e89126de7feaf3";
                break;


            // 集拍照相机 taku"
            case "com.mxyk.jipaizhaoxiangji":
                CommonAPI.HOST = "https://api.hejvnpeef.site/";
                CommonAPI.APPID = "5941086";
                CommonAPI.TAKU_APPID = "a6b0fd77b0c6dd";
                CommonAPI.TAKU_APPKEY = "aa946fb5c66e68dd0ec7177c5f04663bb";
                CommonAPI.APP_RELEASE_APPID = "1a7eb45bf5a96b9bcaf36ed4d53ca1b5";
                CommonAPI.RELEASE_SSK = "bc3c49ae79aacee44a683fb41780570912c67648caec2d2391e9d0607050ffcc";
                CommonAPI.umID = "6b122bb2a0e89126de7fef90";
                break;



        }

    }



}
