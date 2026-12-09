package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//
            //阳芯云伴天气
            case "com.syst.tongwensaomiao":
                CommonAPI.HOST = "https://api.nunpingli.cn/";
                CommonAPI.APPID = "5884771";
                CommonAPI.APP_RELEASE_APPID = "7304ed3d3710b649";
                CommonAPI.RELEASE_SSK = "53d29823723835ffc0b98efdbb064c55";
                CommonAPI.umID = "6b18f794a13f625a22fe66a2";
                break;



        }

    }

}
