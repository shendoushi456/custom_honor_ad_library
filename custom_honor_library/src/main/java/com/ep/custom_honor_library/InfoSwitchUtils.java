package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){

            //长风途览天气
            case "com.shnineo.changfengtulanweather":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5894847";
                CommonAPI.APP_RELEASE_APPID = "2df8b40b1c990a92c2dfec1b0243eef8";
                CommonAPI.RELEASE_SSK = "d5929e806684c06682a70334e04a56864000b34d2bbb9bc399ecebf26a0737d5";
                CommonAPI.umID = "6af425016545637cd650d291";
                break;


        }

    }

}
