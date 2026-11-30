package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            //沧野绘画
            case "com.shninef.cangyezaojinghuihua":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5933624";
                CommonAPI.APP_RELEASE_APPID = "50f6517127c878654ff8b3eb17b02540";
                CommonAPI.RELEASE_SSK = "3a18b75bdfb17ebb2d7e22768cdfcc285f7ce04e9e5968184416eedd4ae7e48a";
                CommonAPI.umID = "6b0cec262b097e0d6487127b";
                break;

            //流光定格相机
            case "com.shninef.liuguangdinggexiangji":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5933626";
                CommonAPI.APP_RELEASE_APPID = "05811729d4e903a9935303a163e2441e";
                CommonAPI.RELEASE_SSK = "0992a040445c813b7089555b737bb32d493671a8fa07c45ff8a2907f5a8e6491";
                CommonAPI.umID = "6b0cec6d2b097e0d64871283";
                break;



        }

    }

}
