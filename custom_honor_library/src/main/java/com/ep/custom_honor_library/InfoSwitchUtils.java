package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            //清册灵录扫描
            case "com.shnineh.qingcelinglusao":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5900782";
                CommonAPI.APP_RELEASE_APPID = "99c4011e6d2cb122b6200137be4464f3";
                CommonAPI.RELEASE_SSK = "4084576e9e7880e5fb1c8f167f3bbbfe0ac2abeca7a02a9ce83c3c86a99b3901";
                CommonAPI.umID = "6b28cc1740f665394894da3c";
                break;


            //清朔文译翻译
            case "com.shnineh.qingshuowenyifanyi":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5900856";
                CommonAPI.APP_RELEASE_APPID = "47e7d138f7fa15bd9b43ed67dc9e8983";
                CommonAPI.RELEASE_SSK = "bcb347db62ad52b102c91e065ce1d1801ff725fd6ee6e3c882ba3787d3c68c4f";
                CommonAPI.umID = "6b06ca9a2b097e0d647ffb14";
                break;


            //澜纱幻画绘画
            case "com.shnineh.lanshahuanhuahuihua":
                CommonAPI.HOST = "https://api.fumanban.cn/";
                CommonAPI.APPID = "5900914";
                CommonAPI.APP_RELEASE_APPID = "72c3d91567593e2d9ac25bd83431d97f";
                CommonAPI.RELEASE_SSK = "b34b43c1687de92f147bbc9c66bca3c55976d9bb9d27aa04e7d3ed11e69619d9";
                CommonAPI.umID = "6b06cab22b097e0d647ffb15";
                break;

        }

    }

}
