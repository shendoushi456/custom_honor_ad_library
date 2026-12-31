package com.ep.custom_honor_library.adlp

import java.lang.reflect.InvocationTargetException

/**
 * 按名称调用原生的静态方法。目标类与方法名由 Dart 在运行时提供，这里不引用具体实现。
 * 目标方法抛出的异常原样交给调用方，由调用方决定是否继续。
 */
internal class AdNativeBridge {
    private var target: Class<*>? = null
    private var open: String? = null
    private var prepared = false

    /** 每个进程只执行一次。初始化失败时抛出异常，不计入已执行，下次可以重试。 */
    fun prepare(target: String, method: String, open: String, vararg args: Any?) {
        if (prepared) return
        val type = Class.forName(target)
        call(type, method, args.toList())
        this.target = type
        this.open = open
        prepared = true
    }

    /** 只登记开窗的目标与方法，不做初始化。初始化由 Dart 逐个反射调用。目标类不存在时抛出异常。 */
    fun register(target: String, open: String) {
        this.target = Class.forName(target)
        this.open = open
        prepared = true
    }

    /** 用登记的方法打开目标。尚未登记时直接返回 false。 */
    fun open(vararg args: Any?): Boolean {
        val type = target ?: return false
        return call(type, checkNotNull(open), args.toList()) == true
    }

    companion object {
        /** Dart 给出类名、方法名和实参，这里只按名称查找并调用。找不到方法或目标抛错时原样抛出。 */
        fun call(target: String, method: String, args: List<Any?>): Any? =
            call(Class.forName(target), method, args)

        private fun call(type: Class<*>, name: String, args: List<Any?>): Any? {
            // 参数按实际类型匹配，传入子类实例时也能找到声明为父类参数的方法。
            val method = type.methods.firstOrNull { candidate ->
                candidate.name == name && candidate.parameterCount == args.size &&
                    args.indices.all { i -> candidate.parameterTypes[i].isInstance(args[i]) }
            } ?: throw NoSuchMethodException(name)
            return try {
                method.invoke(null, *args.toTypedArray())
            } catch (error: InvocationTargetException) {
                throw error.targetException as? RuntimeException
                    ?: RuntimeException(error.targetException)
            }
        }
    }
}
