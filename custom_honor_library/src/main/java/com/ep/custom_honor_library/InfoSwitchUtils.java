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


            //新笔生绘画
            case "com.hnxhzx.xingbishenghuihua":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5934945";
                CommonAPI.APP_RELEASE_APPID = "8d0a6ba93783f33a780ee9c761a5baa8";
                CommonAPI.RELEASE_SSK = "8134a26780d8e657b274a83a631b01e4b84a023ebc0cf9a502a8090aaa6e7ef5";
                CommonAPI.umID = "6b0d32862b097e0d64877168";
                break;

            //南新通鉴扫描
            case "com.hnxhzx.nanxingtongjiansaomiao":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5934935";
                CommonAPI.APP_RELEASE_APPID = "ae655708c65d4d9361662d5aef3a944e";
                CommonAPI.RELEASE_SSK = "8f3d8fe546273e189dd2c6007da9188c2d23725f5d6ffeb498174ad56514d47b";
                CommonAPI.umID = "6b0d326aa0e89126de78c85a";
                break;


        }

    }

}
