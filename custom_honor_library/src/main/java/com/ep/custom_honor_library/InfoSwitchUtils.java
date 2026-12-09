package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){

            case "com.syst.tongwensaomiao":
                CommonAPI.HOST = "https://api.nunpingli.cn/";
                CommonAPI.APPID = "5884771";
                CommonAPI.APP_RELEASE_APPID = "7304ed3d3710b649";
                CommonAPI.RELEASE_SSK = "53d29823723835ffc0b98efdbb064c55";
                CommonAPI.umID = "6b18f794a13f625a22fe66a2";
            case "com.syxqd.yunguangxiangji":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5897299";
                CommonAPI.APP_RELEASE_APPID = "5febe2589de7b588846c10e432b55b73";
                CommonAPI.RELEASE_SSK = "324b9e926931a6146369b1a0995834ebaee10dfc67f3063d36ff79443b113b81";
                CommonAPI.umID = "6af16cf76545637cd644cbc6";
                break;

        }

    }

}
