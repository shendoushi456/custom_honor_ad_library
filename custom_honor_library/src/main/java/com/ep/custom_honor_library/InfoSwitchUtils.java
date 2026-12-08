package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//
            //阳芯云伴天气
            case "com.syxcs.yangxinyuanbantianqi":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5944595";
                CommonAPI.APP_RELEASE_APPID = "06092946fd0c23bae60f5c4a488d03ca";
                CommonAPI.RELEASE_SSK = "dcdeeee633f6dc8d707f65490bb2a1665c8909abbcaaecf133e1c2db0d5a16f6";
                CommonAPI.umID = "6b177333a0e89126de8602e0";
                break;


            //知映照相机
            case "com.syxcs.zhiyinzhaoxiangji":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5944601";
                CommonAPI.APP_RELEASE_APPID = "b69bfd28b7b722561948cc68ce3c6137";
                CommonAPI.RELEASE_SSK = "3b935177e366105c7a4138df23ab5fdc7bfb9c6862101e4e202c9a4535567db1";
                CommonAPI.umID = "6b17736aa0e89126de860301";
                break;


            //阳芯云伴天气 "
            case "com.syxcs.yangxinyuanbantianqi":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5944595";
                CommonAPI.APP_RELEASE_APPID = "06092946fd0c23bae60f5c4a488d03ca";
                CommonAPI.RELEASE_SSK = "dcdeeee633f6dc8d707f65490bb2a1665c8909abbcaaecf133e1c2db0d5a16f6";
                CommonAPI.umID = "6b177333a0e89126de8602e0";
                break;

            //知映照相机 "
            case "com.syxcs.zhiyinzhaoxiangji":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5944601";
                CommonAPI.APP_RELEASE_APPID = "b69bfd28b7b722561948cc68ce3c6137";
                CommonAPI.RELEASE_SSK = "3b935177e366105c7a4138df23ab5fdc7bfb9c6862101e4e202c9a4535567db1";
                CommonAPI.umID = "6b17736aa0e89126de860301";
                break;



        }

    }

}
