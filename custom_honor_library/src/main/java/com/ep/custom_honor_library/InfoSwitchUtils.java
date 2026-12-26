package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            // 途达驾考 taku"
            case "com.qxd.tudajiakao":
                CommonAPI.HOST = "https://api.shenyangqixiaodian.top/";
                CommonAPI.APPID = "";
                CommonAPI.TAKU_APPID = "a6b2cbf6e235e2";
                CommonAPI.TAKU_APPKEY = "a30cddd0ab32620dc0f62ffafb0d85748";
                CommonAPI.APP_RELEASE_APPID = "e85f0038a64e875742a861ed72bac85e";
                CommonAPI.RELEASE_SSK = "9b7c3c2f912ddf16ada56acb7f1bf2cf11c9b70ccad9a5a4dbf13dda6b92746e";
                CommonAPI.umID = "6b2f6e376705f523266acee6";
                break;

        // 柔夕光意绘画 taku"
            case "com.qxd.rouxiguangyihuihua":
                CommonAPI.HOST = "https://api.shenyangqixiaodian.top/";
                CommonAPI.APPID = "";
                CommonAPI.TAKU_APPID = "a6b2cbf6f2a0d6";
                CommonAPI.TAKU_APPKEY = "a9dde11417f4900b1231d58643d0e8f8d";
                CommonAPI.APP_RELEASE_APPID = "38d4cf1301f59e80cf772d029ecd3ee3";
                CommonAPI.RELEASE_SSK = "505b943bd4e18be8f74370c7170cd61a8b6def34d15e6b4f1a963e1e34917935";
                CommonAPI.umID = "6b2f6f2140f665394899febd";
                break;



        }

    }



}
