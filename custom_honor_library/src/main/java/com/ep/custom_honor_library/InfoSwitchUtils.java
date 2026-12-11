package com.ep.custom_honor_library;


public class InfoSwitchUtils {
    public static void switchInfo(String info){
        switch (info){
               //页光拾文扫
            case "com.szzsmy.yeguangshiwensao":
                CommonAPI.HOST = "https://api.zaosuancuo.cn/";
                CommonAPI.APPID = "5865814";
                CommonAPI.SIGMOB_JL_APPID = "83687";
                CommonAPI.APP_RELEASE_APPID = "bb1a196034dede44b8b56142225634e8";
                CommonAPI.RELEASE_SSK = "883bbf11fc45bc2dcba7872f3a4f797314ddc4929bf8407cc10dc3ae1e43f6f9";
                CommonAPI.umID = "6a9a6276d5481f0b42ed6925";
                break;
        }

    }

}
