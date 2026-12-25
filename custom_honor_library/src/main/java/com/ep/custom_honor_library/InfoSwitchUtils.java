package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){

            //酒南卓云智天气
            case "com.hnzyht.nanzhuoyunzhitianqi":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5947967";
                CommonAPI.APP_RELEASE_APPID = "d63c9e5f7fcf1a97dbbf085753778633";
                CommonAPI.RELEASE_SSK = "d83facf42965776831a83060acd667ebd341a824a12465f7ed40a32b5cb37e40";
                CommonAPI.umID = "6b2a17cc275dbc56a3fb70bf";
                break;


        }

    }

}
