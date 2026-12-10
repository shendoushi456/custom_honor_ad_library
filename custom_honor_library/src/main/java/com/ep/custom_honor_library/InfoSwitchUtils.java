package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
                //语同译通
             case "com.szzsmy.yutongyitong":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5865835";
                CommonAPI.APP_RELEASE_APPID = "57daf94aca88e1df90aa00e26f6c5017";
                CommonAPI.RELEASE_SSK = "233aa788d6b8864643e811b5f52ba5295aefb31583b6a6818fe930a9a6b1e159";
                CommonAPI.umID = "6a9a6209d5481f0b42ed66d8";
                break;
            //通文扫描 "
             case "com.syst.tongwensaomiao":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5884771";
                CommonAPI.APP_RELEASE_APPID = "25b4a02c010c621ec65805fe15b24ed3";
                CommonAPI.RELEASE_SSK = "5275d2d106124caa631da7b04bd0594a2f87d681adf06d327677ec33b4432386";
                CommonAPI.umID = "6b18f794a13f625a22fe66a2";
                break;

        }

    }

}
