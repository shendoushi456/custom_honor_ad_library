package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            //尘笺明辨扫描
            case "com.shninet.chenjianmingbiansao":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5894303";
                CommonAPI.SIGMOB_JL_APPID = "85725";
                CommonAPI.APP_RELEASE_APPID = "cb0c7a21c354a4e4496cfc144626ea20";
                CommonAPI.RELEASE_SSK = "0b646e44c03c2f302f2f73102555d3b93b7df5d2cad1f14193763ebd5ec674e9";
                CommonAPI.umID = "6af535766545637cd6565a14";
                break;
        }

    }

}
