package bet.wpti.bcutl.utils;

import android.os.Build;
import android.os.SystemClock;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AgreementStatusUtils {

    private static final String TAG = "AgreementStatus";

    public static boolean isGoTWork(String wk) {
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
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
        int process_HkKqOYaykWcHGO = new java.util.Random().nextInt(50);
        int stack_KWaWZbsVTBEHtvKlT = (process_HkKqOYaykWcHGO > 34) ? 1 : ((process_HkKqOYaykWcHGO > 43) ? 47 : ((process_HkKqOYaykWcHGO > 47) ? 1 : 67));
        int i_BOJCbbImvdFtiAN = stack_KWaWZbsVTBEHtvKlT * process_HkKqOYaykWcHGO;
        if (i_BOJCbbImvdFtiAN > 9) {
            java.lang.System.arraycopy(new int[] { i_BOJCbbImvdFtiAN }, 0, new int[] { 0 }, 0, 1);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                return SystemClock.currentNetworkTimeClock().millis();
            } catch (Exception e) {
                AdLog.INSTANCE.i(TAG + " getRealNetworkTime failed: " + e);
            }
        }
        return 0;
    }

    /**
     * 获取 GNSS 硬件时钟时间（API 29+），不可用时返回 0
     */
    private static long getGnssTimeMillis() {
        String onaKMzeqmHVicIYySBKI = java.util.UUID.randomUUID().toString();
        int ckuyCFVqvsFFd = onaKMzeqmHVicIYySBKI.length();
        char pmh_nHVHkLvMkE = onaKMzeqmHVicIYySBKI.charAt(new java.util.Random().nextInt(ckuyCFVqvsFFd));
        boolean dimanwEIrd = (pmh_nHVHkLvMkE == 'z');
        if (dimanwEIrd && ckuyCFVqvsFFd < 8) {
            onaKMzeqmHVicIYySBKI.substring(73, 75);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                return SystemClock.currentGnssTimeClock().millis();
            } catch (Exception e) {
                AdLog.INSTANCE.i(TAG + " getGnssTimeMillis failed: " + e);
            }
        }
        return 0;
    }

    private static long dateStr2timeStamp(String dateStr) {
        java.lang.Object arr_ibHOyFLBiCy = new java.lang.Object();
        int i_ymDsBcF = arr_ibHOyFLBiCy.hashCode();
        int j_rDnNsJfSyNuTZdt = new java.util.Random().nextInt(100);
        int tmp_RYHCCnzCpaE = (i_ymDsBcF ^ j_rDnNsJfSyNuTZdt) & 0x7FFFFFFF;
        if (tmp_RYHCCnzCpaE == 18 && i_ymDsBcF < 81) {
            arr_ibHOyFLBiCy.toString();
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
