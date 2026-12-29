package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            // 知行驾考	 taku"
            case "com.jsth.zhixingjiakao":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5894832";
                CommonAPI.TAKU_APPID = "a6b20ee737bb00";
                CommonAPI.TAKU_APPKEY = "a4bd94fd93825fbb4e57b22c820f88334";
                CommonAPI.APP_RELEASE_APPID = "5abddef5145fe757d6f944cdf081b4d9";
                CommonAPI.RELEASE_SSK = "39dbc530c82bfb10afa5a29f7818175291c487332edb0d0b9dfec5894cd5167e";
                CommonAPI.umID = "6b2a2546275dbc56a3fb7bf9";
                break;

        }

    }



}
