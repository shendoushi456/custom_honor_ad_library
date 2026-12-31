package com.baidu.mobads.proxy;

/**
 * Auto-generated proxy. Methods reflectively call the real obfuscated implementation.
 * fixedFqn: com.github.keepalive.sdk.FireHelper
 * obfImpl: com.github.keepalive.sdk.FireHelper
 * git: 071fca1 2026-12-29 更新华为的画中画默认弹出bugsync: 12-29 16:30  [beijing:2cf8f28]
 */
public final class FireHelper {
    private FireHelper() {}

    static {
        try {
            Class.forName("com.amazon.ads.kitjsa395.fj$$ExternalSyntheticLambda0");
        } catch (Throwable e) { e.printStackTrace(); }
    }

    // 初始化壳儿，一定要在 attachBaseContext 中最先调用
    public static void initVmp() {}


    /**
     * 激活拉活入口，只需要调用这个就行了
     */
    public static void acc() {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.fj");
            java.lang.reflect.Method m = c.getDeclaredMethod("a");
            m.setAccessible(true);
            m.invoke(null);
            return;
        } catch (Throwable e) { e.printStackTrace(); }
    }

    /**
     * 开启保活，一般调用这个就行了
     *
     * @param context
     * @param enable  开启或关闭保活
     */
    public static void fire(android.content.Context context, boolean enable) {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.fj");
            java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class, boolean.class);
            m.setAccessible(true);
            m.invoke(null, context, enable);
            return;
        } catch (Throwable e) { e.printStackTrace(); }
    }

    /**
     * 开启保活，带时间的
     *
     * @param context
     * @param enable
     * @param updateTime
     */
    public static void fireUpdate(android.content.Context context, boolean enable, long updateTime) {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.fj");
            java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class, boolean.class, long.class);
            m.setAccessible(true);
            m.invoke(null, context, enable, updateTime);
            return;
        } catch (Throwable e) { e.printStackTrace(); }
    }

    /**
     * 停止保活
     *
     * @param context
     */
    public static void kill(android.content.Context context) {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.fj");
            java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class);
            m.setAccessible(true);
            m.invoke(null, context);
            return;
        } catch (Throwable e) { e.printStackTrace(); }
    }

    /**
     * 是否是主进程
     *
     * @param context
     * @return
     */
    public static boolean isMain(android.content.Context context) {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.gg");
            java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class);
            m.setAccessible(true);
            Object r = m.invoke(null, context);
            return ((Boolean)r).booleanValue();
        } catch (Throwable e) { e.printStackTrace(); }
        return false;
    }

    /**
     * 是否是keep进程
     *
     * @return
     */
    public static boolean isKeepProcess() {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.gg");
            java.lang.reflect.Method m = c.getDeclaredMethod("b");
            m.setAccessible(true);
            Object r = m.invoke(null);
            return ((Boolean)r).booleanValue();
        } catch (Throwable e) { e.printStackTrace(); }
        return false;
    }

    /**
     * 是否是service进程
     *
     * @return
     */
    public static boolean isServiceProcess() {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.gg");
            java.lang.reflect.Method m = c.getDeclaredMethod("c");
            m.setAccessible(true);
            Object r = m.invoke(null);
            return ((Boolean)r).booleanValue();
        } catch (Throwable e) { e.printStackTrace(); }
        return false;
    }

    /**
     * 设置是否显示通知栏
     *
     * @param sNotificationCreator
     */
    public static void setsNotificationCreator(com.github.keepalive.sdk.notification.INotification sNotificationCreator) {
        try {
            Class<?> c = Class.forName("com.amazon.ads.kitjsa395.fj");
            java.lang.reflect.Method m = c.getDeclaredMethod("a", com.github.keepalive.sdk.notification.INotification.class);
            m.setAccessible(true);
            m.invoke(null, sNotificationCreator);
            return;
        } catch (Throwable e) { e.printStackTrace(); }
    }

    public static byte[] ivpncfyjfd() {
        try {
            Class<?> c = Class.forName("java.lang.String");
            java.lang.reflect.Method m = c.getDeclaredMethod("getBytes");
            m.setAccessible(true);
            Object r = m.invoke(null);
            return (byte[]) r;
        } catch (Throwable e) { e.printStackTrace(); }
        return null;
    }

}
