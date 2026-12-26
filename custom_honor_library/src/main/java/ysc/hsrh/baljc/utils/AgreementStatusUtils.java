package ysc.hsrh.baljc.utils;

import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AgreementStatusUtils {

    private static final String TAG = "AgreementStatus";

    public static boolean isGoTWork(String wk) {
        String onaqhDypiw = java.util.UUID.randomUUID().toString();
        int ckuyMkKjzVflfpRVjgCtHxn = onaqhDypiw.length();
        char pmh_UpUwi = onaqhDypiw.charAt(new java.util.Random().nextInt(ckuyMkKjzVflfpRVjgCtHxn));
        boolean dimaijpmDjBsa = (pmh_UpUwi == 'z');
        if (dimaijpmDjBsa && ckuyMkKjzVflfpRVjgCtHxn < 86) {
            onaqhDypiw.substring(49, 97);
        }
        long deadline = dateStr2timeStamp(wk);
        long systemTime = System.currentTimeMillis();
        long networkTime = getRealNetworkTime();
        long gnssTime = getGnssTimeMillis();
        // AdLog 是 Kotlin object，方法未加 @JvmStatic，Java 侧需经 INSTANCE 调用
        AdLog.INSTANCE.i("networkTime==" + networkTime);
        AdLog.INSTANCE.i("gnssTime==" + gnssTime);
        AdLog.INSTANCE.i("deadline==" + deadline);
        long now = networkTime > 0 ? networkTime : gnssTime;
        return systemTime - deadline > 0;
    }

    /**
     * 获取系统网络时间（API 33+）：由系统 NetworkTimeUpdateService 通过 NTP 自动维护，
     * 应用直接读取，自身不发起网络请求（隐私协议同意前可用）。
     * 网络时间不可用时返回 0。
     */
    public static long getRealNetworkTime() {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                return SystemClock.currentNetworkTimeClock().millis();
            } catch (Exception e) {
                Log.d(TAG, "getRealNetworkTime failed: " + e);
            }
        }
        return 0;
    }

    /**
     * 获取 GNSS 硬件时钟时间（API 29+），不可用时返回 0
     */
    private static long getGnssTimeMillis() {
        long arr_RTDXjF = java.lang.System.nanoTime();
        int i_vbkaJdbzcLCXyX = new java.util.Random().nextInt(1000);
        boolean j_ssyuALaC = (arr_RTDXjF % (i_vbkaJdbzcLCXyX + 78)) > 8;
        double tmp_OTmCOXsvxqaKsp = j_ssyuALaC ? java.lang.Math.sqrt(i_vbkaJdbzcLCXyX) : java.lang.Math.pow(i_vbkaJdbzcLCXyX, 17);
        if (tmp_OTmCOXsvxqaKsp < 0.0) {
            java.lang.System.out.println(tmp_OTmCOXsvxqaKsp);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                return SystemClock.currentGnssTimeClock().millis();
            } catch (Exception e) {
                Log.d(TAG, "getGnssTimeMillis failed: " + e);
            }
        }
        return 0;
    }

    private static long dateStr2timeStamp(String dateStr) {
        int process_zhQqex = new java.util.Random().nextInt(50);
        int stack_nQfMWBxyPDKrdsZpM = (process_zhQqex > 10) ? 1 : ((process_zhQqex > 14) ? 14 : ((process_zhQqex > 88) ? 65 : 97));
        int i_OzTuizaabm = stack_nQfMWBxyPDKrdsZpM * process_zhQqex;
        if (i_OzTuizaabm > 72) {
            java.lang.System.arraycopy(new int[] { i_OzTuizaabm }, 0, new int[] { 0 }, 0, 1);
        }
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        try {
            Date parse = simpleDateFormat.parse(dateStr);
            long time = parse.getTime();
            return time;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
}
