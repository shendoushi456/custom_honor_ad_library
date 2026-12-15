package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){

            //星擎气象快报
            case "com.syxcs.zhiyinzhaoxiangji":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5944601";
                CommonAPI.APP_RELEASE_APPID = "b69bfd28b7b722561948cc68ce3c6137";
                CommonAPI.RELEASE_SSK = "3b935177e366105c7a4138df23ab5fdc7bfb9c6862101e4e202c9a4535567db1";
                CommonAPI.umID = "6b17736aa0e89126de860301";
                break;

            //数擎达翻译
            case "com.xhq.shuqingdafanyi":
                CommonAPI.HOST = "https://api.xinghanqing.com/";
                CommonAPI.APPID = "5946033";
                CommonAPI.APP_RELEASE_APPID = "ba97e024c3f58094e3fa6e88809868ff";
                CommonAPI.RELEASE_SSK = "2f7d26581d51d934a937b9cc0ba46d234b056428ace09c3ead0d58574dc75a71";
                CommonAPI.umID = "6b1a1db292fe314c186c6605";
                break;


        }

    }

}
