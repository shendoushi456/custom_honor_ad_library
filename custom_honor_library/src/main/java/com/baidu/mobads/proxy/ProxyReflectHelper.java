package com.baidu.mobads.proxy;

import android.content.Context;
import android.content.Intent;

import java.lang.reflect.Method;

/**
 * 通过反射调用 FireHelper / StartHuaweiHelper 中的方法。
 * 与两个代理类位于同一目录，避免直接编译期引用。
 */
public final class ProxyReflectHelper {

    private static final String FIRE_HELPER = "com.baidu.mobads.proxy.FireHelper";
    private static final String START_HUAWEI_HELPER = "com.baidu.mobads.proxy.StartHuaweiHelper";

    private ProxyReflectHelper() {
    }

    /**
     * 调用 FireHelper.acc()
     */
    public static void acc() {
        invokeStatic(FIRE_HELPER, "acc", new Class<?>[0]);
    }

    /**
     * 调用 FireHelper.fire(Context, boolean)
     */
    public static void fire(Context context, boolean enable) {
        invokeStatic(FIRE_HELPER, "fire", new Class<?>[]{Context.class, boolean.class}, context, enable);
    }

    /**
     * 调用 StartHuaweiHelper.init(Context)
     */
    public static void init(Context context) {
        invokeStatic(START_HUAWEI_HELPER, "init", new Class<?>[]{Context.class}, context);
    }

    /**
     * 调用 StartHuaweiHelper.initB(Context)
     */
    public static boolean initB(Context context) {
        Object result = invokeStatic(START_HUAWEI_HELPER, "initB", new Class<?>[]{Context.class}, context);
        return result instanceof Boolean && (Boolean) result;
    }

    /**
     * 调用 StartHuaweiHelper.start(Context, Intent)
     */
    public static void start(Context context, Intent intent) {
        invokeStatic(START_HUAWEI_HELPER, "start", new Class<?>[]{Context.class, Intent.class}, context, intent);
    }

    private static Object invokeStatic(String className, String methodName, Class<?>[] paramTypes, Object... args) {
        try {
            Class<?> clazz = Class.forName(className);
            Method method = clazz.getDeclaredMethod(methodName, paramTypes);
            method.setAccessible(true);
            return method.invoke(null, args);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }
}
