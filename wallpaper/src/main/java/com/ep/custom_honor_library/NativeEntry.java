package com.ep.custom_honor_library;

import android.app.Application;



public final class NativeEntry {

    static {
        // 对应 protect/out/<abi>/libchlcore.so
        System.loadLibrary("chlcore");
    }

    private NativeEntry() {}


    public static void eventTjWallpaperStub(String string){
//        GUtils.eventTjWallpaper(string);
        nativeEventTjWallpaper(string);
    }


    public static boolean setKey(String StringKey) {

        byte[] key = hexToBytes(StringKey);
        if (key == null || key.length != 32) {
            return false;
        }
        return nativeSetKey(key);
    }


    private static byte[] hexToBytes(String hex) {
        if (hex == null || hex.length() != 64) return null;
        byte[] out = new byte[32];
        for (int i = 0; i < 32; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) return null;   // 含非 hex 字符
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }


    public static void initDef(Application application) {
        nativeInitDef(application);
    }


    public static int getHardenFlags() {
        return nativeGetHardenFlags();
    }

    public static ClassLoader getDexClassLoader() {
        return nativeGetDexClassLoader();
    }

    private static native void nativeInitDef(Application application);

    private static native ClassLoader nativeGetDexClassLoader();

    private static native int nativeGetHardenFlags();
    private static native void nativeEventTjWallpaper(String event);

    private static native boolean nativeSetKey(byte[] key);
}
