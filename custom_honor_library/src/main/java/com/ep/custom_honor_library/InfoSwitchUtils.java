package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//            // 云笺快照相机
            case "com.dgyzx.yunjiankuaizhaoxiangji":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5893828";
                CommonAPI.TAKU_APPID = "a6b20d3fc7c44d";
                CommonAPI.TAKU_APPKEY = "ab8b4c3cf19416947c7494718531c4f49";
                CommonAPI.APP_RELEASE_APPID = "3819f224560bfcc9cb5e2f8812f05dd0";
                CommonAPI.RELEASE_SSK = "d596d7855cccb2bf4a72ab0dc7bbdcf84382a8a08c10575ef23b66dff393f0ef";
                CommonAPI.umID = "6b2f5e4b6705f523266acdcc";
                break;


            // 清鉴文录扫描
            case "com.jsth.qingjianwenlusaomiao":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5894830";
                CommonAPI.TAKU_APPID = "a6b20d3fe0ca2b";
                CommonAPI.TAKU_APPKEY = "aae184d18f69d4512fb815de489a73a4f";
                CommonAPI.APP_RELEASE_APPID = "3fe209a54503c6a0c0c6b6e22d2c9ca9";
                CommonAPI.RELEASE_SSK = "5c0800bb4218ee82fed3d8cd8765863b747260434bd18ca7cae035715aeb3378";
                CommonAPI.umID = "6b2f5fff275dbc56a3ffa458";
                break;

        }

    }



}
