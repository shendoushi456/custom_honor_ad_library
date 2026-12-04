package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
            // 彩星天气 taku
            case "com.gzyc.xingguanyunlu":
                CommonAPI.HOST = "https://api.longqinrui.cn/";
                CommonAPI.APPID = "5921173";
                CommonAPI.TAKU_APPID = "a6b0ce70923a8e";
                CommonAPI.TAKU_APPKEY = "a616f00dcfd98c26993c83e0325df7246";
                CommonAPI.APP_RELEASE_APPID = "1079ee6b87850ec03f8be2fe685ee7f7";
                CommonAPI.RELEASE_SSK = "911cc34e05f9cb27b34e734aeb5e007e6a044bb78cb550f2f8f45dbf7119eb1d";
                CommonAPI.umID = "6b0d153e2b097e0d64873e04";
                break;


            // 云译智联 taku
            case "com.hbkmx.yunyizhilian":
                CommonAPI.HOST = "https://api.qxssgsh.cn/";
                CommonAPI.APPID = "5818682";
                CommonAPI.TAKU_APPID = "a6b0ce70a4ec6d";
                CommonAPI.TAKU_APPKEY = "a473f6160564baa48d9cb2df336a20b76";
                CommonAPI.APP_RELEASE_APPID = "eecd987dcf1689d798388705291ca51e";
                CommonAPI.RELEASE_SSK = "c20f13f8e95271831f8b0b4797f81c1506ce00ed9fac5d7555af843f19fee792";
                CommonAPI.umID = "6b0d15b12b097e0d64873e5f";
                break;

        // 捷译随身行 taku
            case "com.hbtym.jieyisuishengxing":
                CommonAPI.HOST = "https://api.wuzilan.top/";
                CommonAPI.APPID = "5836106";
                CommonAPI.TAKU_APPID = "a6b07f144363a0";
                CommonAPI.TAKU_APPKEY = "a8a07c386634a7aa42fd8ed3c4a7741f9";
                CommonAPI.APP_RELEASE_APPID = "6ec7e9975e4753d1415f87f01f113986";
                CommonAPI.RELEASE_SSK = "cae1da354d4d5283543929a1b8ae6a0f770808ea36279ec9acf8fe5575502169";
                CommonAPI.umID = "6a2d1676cbfa6959515b5822";
                break;


            // 晴川晓雾 taku
            case "com.whhqz.qingchuanxiaowu":
                CommonAPI.HOST = "https://api.wuzilan.top/";
                CommonAPI.APPID = "5833516";
                CommonAPI.TAKU_APPID = "a6b0a90f54a3f6";
                CommonAPI.TAKU_APPKEY = "a7a9143a26548e4b26b4f78af007546e9";
                CommonAPI.APP_RELEASE_APPID = "443be6b137b80aad1a29bf4e27c70ae4";
                CommonAPI.RELEASE_SSK = "df2c167cb7e9e9d0808ca84351615fd08ac4356ec1fa64116fa65f6e309f1098";
                CommonAPI.umID = "6a2161169a7f376488f012e0";
                break;

            // 速扫智识 taku
            case "com.whhqz.susaozhishi":
                CommonAPI.HOST = "https://api.wuzilan.top/";
                CommonAPI.APPID = "5832260";
                CommonAPI.TAKU_APPID = "a6b0a90f6171e7";
                CommonAPI.TAKU_APPKEY = "a723dcbe7de4340d805c9d5435c97ddfa";
                CommonAPI.APP_RELEASE_APPID = "6b2796f3df2cc4690f1cae8fa47506f3";
                CommonAPI.RELEASE_SSK = "243b4247f3d7589d295b36db5fad11eb1eb6dd1d3776db95ec85a24dfdb8afa1";
                CommonAPI.umID = "6b052faf863270068cdd999e";
                break;


            // 绘艺小筑家 taku
            case "com.hbjdn.huiyixiaozhujia":
                CommonAPI.HOST = "https://api.zhangningjiang1.top/";
                CommonAPI.APPID = "5851496";
                CommonAPI.TAKU_APPID = "a6b07f1459bfc3";
                CommonAPI.TAKU_APPKEY = "a4178e0648dfdeaf5d9622cc7df367e91";
                CommonAPI.APP_RELEASE_APPID = "d814f83de915f45dde5a057bdfdb3778";
                CommonAPI.RELEASE_SSK = "fe1a0d4f29e884ddee10a4fb27a8dc477c123e423038e5cf68edf6c50f5ba013";
                CommonAPI.umID = "6a548a29cbfa69595175f84b";
                break;

        }

    }



}
