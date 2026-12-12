package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
                //语同译通
             case "com.gzyy.zhichangwangxingdun":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5878853";
                CommonAPI.APP_RELEASE_APPID = "4d97834ec52f39070b6d1ce39971572e";
                CommonAPI.RELEASE_SSK = "5e811bdadb421c7c08f7773faa7fcef31ba1aa6b5365b276dc432b08bbdbe2aa";
                CommonAPI.umID = "6b1cc1506705f5232663bd04";
                break;
        }

    }

}
