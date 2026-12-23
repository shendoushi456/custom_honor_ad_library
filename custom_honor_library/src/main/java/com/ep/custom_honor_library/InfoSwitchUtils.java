package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            // 云岚途观天气	 taku"
            case "com.shninet.yunlantuguanweather":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5894299";
                CommonAPI.TAKU_APPID = "a6af43b3c3e03e";
                CommonAPI.TAKU_APPKEY = "a385250fe8fa503320e81cf562f625a9e";
                CommonAPI.APP_RELEASE_APPID = "a5ed21720e0c90b01057c7ce44de90b7";
                CommonAPI.RELEASE_SSK = "c1c6adbb41a10cc7493756e50bc9dee7d87a51077d67c6593852ee5e5b661c74";
                CommonAPI.umID = "6af52dc0863270068cc66119";
                break;

        }

    }



}
