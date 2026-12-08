package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
//
            //叙白翻译
            case "com.cdtrhy.xubaifanyi":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5935649";
                CommonAPI.APP_RELEASE_APPID = "01e394b7f4438b4cdcfd6ece5cda39c8";
                CommonAPI.RELEASE_SSK = "b8d955b942dbdbcc4fd65894a67e701757bce38a55d99ae5ccf74d71aeee4623";
                CommonAPI.umID = "6b0f8c422b097e0d6488d8d3";
                break;


            //知许绘画阁 "
            case "com.cdtrhy.zhixuhuihuage":
                CommonAPI.HOST = "https://api.hqsr.cn/";
                CommonAPI.APPID = "5935654";
                CommonAPI.APP_RELEASE_APPID = "4aa807d1fb579937a5abb9e3457ee7a8";
                CommonAPI.RELEASE_SSK = "6d2915daa4a4d641f0a5ba642089c72c8f7b615c563c6d24f5725fe0b3423a09";
                CommonAPI.umID = "6b0f8c2b2b097e0d6488d8d1";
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
