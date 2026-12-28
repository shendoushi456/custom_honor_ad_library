package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
               // 识页图鉴扫描
            case "com.lygfjy.shiyetujiansaomiao":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5899077";
                CommonAPI.SIGMOB_JL_APPID = "85645";
                CommonAPI.APP_RELEASE_APPID = "79d2ec38bd7b8baa12471a0be494d577";
                CommonAPI.RELEASE_SSK = "06bd9f190467848fe09b1c8cb5f11d046b53350891be1c54ad50c6daed0bdde6";
                CommonAPI.umID = "6af3e1826545637cd65019b3";
                break;
        }




    }

}
