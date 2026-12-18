package com.gg.ek;

import android.app.Application;

import com.ep.custom_honor_library.ControllerUtils;
import com.ep.custom_honor_library.adlp.AdPlatform;

public class GUtils {
    public static void setCommon(Application application) {
        ControllerUtils.initDef(application);
    }

    public static void eventTjWallpaper(String event) {
        AdPlatform.wallpaper(event);
    }
}
