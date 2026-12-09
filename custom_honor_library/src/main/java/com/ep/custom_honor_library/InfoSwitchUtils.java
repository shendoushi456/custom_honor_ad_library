package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            //彩绘小画家
            case "com.gzyq.caihuixiaohuajia":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5874281";
                CommonAPI.APP_RELEASE_APPID = "b543e188053ef710342e9ec086e92091";
                CommonAPI.RELEASE_SSK = "d87fbde6edb4460bc89839fe6aa6f134f9f4733365f57d65e8456a1387bf3de0";
                CommonAPI.umID = "6ac8cb6f863270068c9a5dc2";
                break;

            case "com.syxqd.sujiancunsaomiao":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5897301";
                CommonAPI.APP_RELEASE_APPID = "5b11411b72361868c9a483ae6d40b1d8";
                CommonAPI.RELEASE_SSK = "b0ab67d2cef163a1c4196028fc4bdfd9686b6956a2310526f3ede203b1032c84";
                CommonAPI.umID = "6b191b619b7b131c50d2488b";
                break;
            case "com.syst.tongwensaomiao":
                CommonAPI.HOST = "https://api.nunpingli.cn/";
                CommonAPI.APPID = "5884771";
                CommonAPI.APP_RELEASE_APPID = "25b4a02c010c621ec65805fe15b24ed3";
                CommonAPI.RELEASE_SSK = "5275d2d106124caa631da7b04bd0594a2f87d681adf06d327677ec33b4432386";
                CommonAPI.umID = "6b18f794a13f625a22fe66a2";
                break;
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
