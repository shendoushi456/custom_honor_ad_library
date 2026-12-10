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



                case "com.syst.manfengletujiakao":
                CommonAPI.HOST = "https://api.nunpingli.cn/";
                CommonAPI.APPID = "5884781";
                CommonAPI.APP_RELEASE_APPID = "0abe73867122a9b0b60b93f66dee4a05";
                CommonAPI.RELEASE_SSK = "0cf086e6ee2da12394f13c1ace4b5e4b59ee95a31cd8c5553d1f07c4419cf3a9";
                CommonAPI.umID = "6aed7685863270068cb8b45b";
                break;


        }

    }

}
