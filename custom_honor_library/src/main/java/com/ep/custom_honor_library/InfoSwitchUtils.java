package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            case "com.syxrc.huabihuiwanxiang":
                CommonAPI.HOST = "https://api.nunpingli.cn/";
                CommonAPI.APPID = "5884755";
                CommonAPI.APP_RELEASE_APPID = "63cbfb58bcf2869042c54a2bcbd6561a";
                CommonAPI.RELEASE_SSK = "b62373b5c69bff5441f1b425704a8ea7c06ade2bdfb71d4229a3876d083979eb";
                CommonAPI.umID = "6ae9a95c6545637cd632917b";
                break;
        }

    }

}
