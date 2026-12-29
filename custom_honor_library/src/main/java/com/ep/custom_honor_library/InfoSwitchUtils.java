package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
          //  跨言互译
            case "com.lygfjy.kuayanhuyi":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5899085";
                CommonAPI.APP_RELEASE_APPID = "cde7dfb7a7ba5808a61a869e660c381c";
                CommonAPI.RELEASE_SSK = "d6a33b5fbf7dc2db6ae85ab930ed38f15a0960d3aeae85614d73b9db9e89c84f";
                CommonAPI.umID = "6b22278e6705f52326657313";
                break;

          //CoolLens影照相机
            case "com.lygfjy.coolLensyingxiangji":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5899078";
                CommonAPI.APP_RELEASE_APPID = "45c9670f24e05c7fc930a0f27d5cefa0";
                CommonAPI.RELEASE_SSK = "f5984ae88f47bc6564cce529fe028dc95873daca03bbbf14b32e0bc4ab2a7815";
                CommonAPI.umID = "6b2204bf275dbc56a3f59162";
                break;


        }

    }

}
