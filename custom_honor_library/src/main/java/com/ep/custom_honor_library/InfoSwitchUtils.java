package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//
            //叙白翻译
            case "com.cdtrhy.xubaifanyi":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5935649";
                CommonAPI.APP_RELEASE_APPID = "01e394b7f4438b4cdcfd6ece5cda39c8";
                CommonAPI.RELEASE_SSK = "b8d955b942dbdbcc4fd65894a67e701757bce38a55d99ae5ccf74d71aeee4623";
                CommonAPI.umID = "6b0f8c422b097e0d6488d8d3";
                break;


            //知许绘画阁 "
            case "com.cdtrhy.zhixuhuihuage":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5935654";
                CommonAPI.APP_RELEASE_APPID = "4aa807d1fb579937a5abb9e3457ee7a8";
                CommonAPI.RELEASE_SSK = "6d2915daa4a4d641f0a5ba642089c72c8f7b615c563c6d24f5725fe0b3423a09";
                CommonAPI.umID = "6b0f8c2b2b097e0d6488d8d1";
                break;






        }

    }

}
