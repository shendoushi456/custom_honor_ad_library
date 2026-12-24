package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
               // 云境瞬译翻译
            case "com.shninet.yunjingshunyifanyi":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5894305";
                CommonAPI.SIGMOB_JL_APPID = "85726";
                CommonAPI.APP_RELEASE_APPID = "eb9c21a3a7aa20876b1a8958e56b7406";
                CommonAPI.RELEASE_SSK = "15b22c71a648cf8c07b648ec66d0e8594cfe8b6084200ea96018cf07d863e303";
                CommonAPI.umID = "6af6d6246545637cd65defb4";
                break;
        }



    }

}
