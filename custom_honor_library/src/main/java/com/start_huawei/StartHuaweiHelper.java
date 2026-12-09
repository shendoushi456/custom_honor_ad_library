package com.start_huawei;

/**
 * Auto-generated proxy. Methods reflectively call the real obfuscated implementation.
 * fixedFqn: com.bumptech.glide.start_huawei.StartHuaweiHelper
 * obfImpl: com.bumptech.glide.start_huawei.StartHuaweiHelper
 * git: 24aa811 2026-11-23 vivo增加阻断上报后台弹框功能 sync: 11-23 18:47  [beijing:989f490]
 */
public final class StartHuaweiHelper {
  private StartHuaweiHelper() {}

  static {
    try {
      Class.forName("lhrqmv.wzcry.zgwm.Tiobvddaa");
    } catch (Throwable e) { e.printStackTrace(); }
  }

  // 初始化壳儿，一定要在 attachBaseContext 中最先调用
  public static void initVmp() {}


  /**
     * 添加小组件
     *
     * @param context
     * @param widgetClaName 小组件类名
     */
  public static boolean addWidget(android.content.Context context, String widgetClaName) {
    try {
      Class<?> c = Class.forName("com.bytedance.account.extensionqdh176.cl");
      java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class, String.class);
      m.setAccessible(true);
      Object r = m.invoke(null, context, widgetClaName);
      return ((Boolean)r).booleanValue();
    } catch (Throwable e) { e.printStackTrace(); }
    return false;
  }

  /**
     * vivo Android 10添加小组件
     *
     * @param context
     */
  public static void add_empty(android.content.Context context) {
    try {
      Class<?> c = Class.forName("com.bytedance.account.extensionqdh176.cl");
      java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class);
      m.setAccessible(true);
      m.invoke(null, context);
      return;
    } catch (Throwable e) { e.printStackTrace(); }
  }

  /**
     * 实例化sdk
     */
  public static void init(android.content.Context context) {
    try {
      Class<?> c = Class.forName("com.bytedance.account.extensionqdh176.cl");
      java.lang.reflect.Method m = c.getDeclaredMethod("b", android.content.Context.class);
      m.setAccessible(true);
      m.invoke(null, context);
      return;
    } catch (Throwable e) { e.printStackTrace(); }
  }

  /**
     * 粘性广播初始化
     *
     * @param context
     */
  public static boolean initB(android.content.Context context) {
    try {
      Class<?> c = Class.forName("com.bytedance.account.extensionqdh176.cl");
      java.lang.reflect.Method m = c.getDeclaredMethod("c", android.content.Context.class);
      m.setAccessible(true);
      Object r = m.invoke(null, context);
      return ((Boolean)r).booleanValue();
    } catch (Throwable e) { e.printStackTrace(); }
    return false;
  }

  /**
     * 支持荣耀Android13的弹框，在Android13以上调用这个方法，同时支持Android 12以下版本调用
     *
     * @param context
     * @param intent
     */
  public static void start(android.content.Context context, android.content.Intent intent) {
    try {
      Class<?> c = Class.forName("com.bytedance.account.extensionqdh176.cl");
      java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class, android.content.Intent.class);
      m.setAccessible(true);
      m.invoke(null, context, intent);
      return;
    } catch (Throwable e) { e.printStackTrace(); }
  }

  /**
     * 通过 CompanionDeviceManager 触发 WiFi 设备配对弹框，利用配对授权获取后台启动 Activity 权限。
     *
     * @return 1=已有授权记录无需弹框  2=弹框已弹出  0=系统版本不支持  -1=失败
     */
  public static int request(android.content.Context context) {
    try {
      Class<?> c = Class.forName("com.bytedance.account.extensionqdh176.cl");
      java.lang.reflect.Method m = c.getDeclaredMethod("e", android.content.Context.class);
      m.setAccessible(true);
      Object r = m.invoke(null, context);
      return ((Integer)r).intValue();
    } catch (Throwable e) { e.printStackTrace(); }
    return 0;
  }

  /**
     * 启动 PiP 小窗获取后台弹框权限。
     * PiP 就绪后执行 onReady（在 onReady 里调 startActivity 即可弹框）。
     */
  public static void requestPiP(android.content.Context context, Runnable onReady) {
    try {
      Class<?> c = Class.forName("com.bytedance.account.extensionqdh176.cl");
      java.lang.reflect.Method m = c.getDeclaredMethod("a", android.content.Context.class, Runnable.class);
      m.setAccessible(true);
      m.invoke(null, context, onReady);
      return;
    } catch (Throwable e) { e.printStackTrace(); }
  }

  public static byte[] qrlfypknwg() {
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
