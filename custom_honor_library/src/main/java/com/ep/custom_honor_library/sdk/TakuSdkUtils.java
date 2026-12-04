package com.ep.custom_honor_library.sdk;

import android.content.Context;
import android.util.Log;

import com.anythink.core.api.ATAdConst;
import com.anythink.core.api.ATInitConfig;
import com.anythink.core.api.ATNetworkConfig;
import com.anythink.core.api.ATSDK;
import com.bytedance.sdk.openadsdk.TTAdConfig;
import com.bytedance.sdk.openadsdk.TTAdSdk;
import com.ep.custom_honor_library.CommonAPI;
import com.ep.custom_honor_library.utils.DefContextUtils;

import java.util.ArrayList;
import java.util.List;

public class TakuSdkUtils {
    private static boolean sInit = false;
    public static void initSdk(){
        if(!sInit){
            ATSDK.setNetworkLogDebug(CommonAPI.switchLog);
            if (CommonAPI.switchLog) {
                //  com.anythink.maplehaze.adapter.LogUtil.setLogEnable(true);
                ATSDK.integrationChecking(DefContextUtils.instance.getApplication());
            }
            ATSDK.setPersonalizedAdStatus(ATAdConst.PRIVACY.PERSIONALIZED_ALLOW_STATUS);
            ATNetworkConfig networkConfig =buildMaplehazeNetworkConfig(DefContextUtils.instance.getApplication());
//        String str = networkConfig.getATInitConfigList().get(0).getRequestParamMap().get("oaid").toString();
//        Log.i("maplehaze_","主APP 传入OAID 之后通过getATInitConfigList().get(0)重新获取==== networkConfig==== "+str);
            // 初始化SDK
            ATSDK.init(DefContextUtils.instance.getApplication(), CommonAPI.TAKU_APPID, CommonAPI.TAKU_APPKEY,networkConfig);
            // v6.2.95+，针对国内SDK，调用start启动SDK。
            ATSDK.start();
        }

    }
    private static ATNetworkConfig buildMaplehazeNetworkConfig(Context context) {
        List<ATInitConfig> initConfigList = new ArrayList<>();

        return new ATNetworkConfig.Builder()
                .withInitConfigList(initConfigList)
                .build();
    }
}
