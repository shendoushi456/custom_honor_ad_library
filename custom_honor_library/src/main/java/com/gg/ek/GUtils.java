package com.gg.ek;

import android.app.Application;
import android.util.Log;

import com.ep.custom_honor_library.ControllerUtils;
import com.ep.custom_honor_library.OnAppClickListener;

public class GUtils {
    public static void setCommon(Application application){
        ControllerUtils.initDef(application);
    }

}
