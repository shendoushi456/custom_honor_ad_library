package com.ep.custom_honor_library;

import com.efs.sdk.base.BuildConfig;

import java.util.ArrayList;
public class CommonAPI {

    public static boolean switchLog = false;
    public static String APP_RELEASE_APPID = BuildConfig.RELEASE_APPID;
    public static String RELEASE_SSK = BuildConfig.RELEASE_SSK;
    public static String VERSION = "";
    public static String HOST = BuildConfig.HOST;
    public static String NET_AAR_MED5 = "";
    public static String APPID = BuildConfig.APPID;

    public static String SIGMOB_JL_APPID = BuildConfig.SIGMOB_JL_APPID;
    public static String TAKU_APPID = BuildConfig.TAKU_APPID;

    public static String TAKU_APPKEY = BuildConfig.TAKU_APPKEY;


    public static String umID = BuildConfig.UM_ID;



    public static int HOUR_TURN_TIME = 1;
    public static int AD_AUTO_CLOSE_TIME = 5;
    public static int MULTI_ADREQUEST_TIMEOUT= 10;
    public static String CONFIG_LIST_TYPE = "sigmob";

    public static ArrayList<Integer> timeCountList = new ArrayList<>();
    public static ArrayList<Integer> timerMinuteList = new ArrayList<>();



    public static final String INTER_TYPE = "inter";
    public static final String INTER_FULL_TYPE = "inter_full";
    public static final String SPLASH_TYPE = "splash";
    public static final String FULL_TYPE = "full_video";
    public static final String REWARD_VIDER_TYPE = "reward_video";


    public static final String INTENT_MIDDLE_FLAG = "intent_middle_flag";
    public static final String INTENT_MIDDLE_INDEX = "intent_middle_index";



    public static final String INTERVAL_AD = "interval_ad";
    public static final String TURN_TOME_ONE = "turn_time_one";


    public static String  AGREE_TJ_POLLING_KEY = "agree_tj_polling_key";


}
