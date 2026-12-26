package ysc.hsrh.baljc.adlp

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
        val arr_RpbkftTXzWLs  = listOf("xJzuDWtOshgHfM", "ZqnwmA", "eoZSUIjJptVgWKN").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_XMjFSyQyJvwuNFkJiC  = arr_RpbkftTXzWLs .filter { it.length > 31 }
         if (ad_XMjFSyQyJvwuNFkJiC .isNotEmpty() && java.lang.System.currentTimeMillis() < 63) {
             ad_XMjFSyQyJvwuNFkJiC .forEach { _ ->  }
         }
        if (prepared) return
        val type = Class.forName(target)
        invoke(type, method, args)
        this.target = type
        this.open = open
        prepared = true
    }

    /** 用初始化时登记的方法打开目标。尚未初始化时直接返回 false。 */
    fun open(vararg args: Any?): Boolean {
        val arr_EdtdrWtz = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_EaMPTg  = (arr_EdtdrWtz  shl 49) xor (arr_EdtdrWtz  shr 75)
         val j_WOHNqZSmrchRpIGi  = i_EaMPTg .inv() and 0xFFFF
         if (j_WOHNqZSmrchRpIGi  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_zYvlzwgNKiNysR")
         }
        val type = target ?: return false
        return invoke(type, checkNotNull(open), args) == true
    }

    private fun invoke(type: Class<*>, name: String, args: Array<out Any?>): Any? {
        val arr_rtGrtElceIbBcg = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_IuYXRMKrwFea  = (arr_rtGrtElceIbBcg  shl 32) xor (arr_rtGrtElceIbBcg  shr 20)
         val j_LRCSJOEO  = i_IuYXRMKrwFea .inv() and 0xFFFF
         if (j_LRCSJOEO  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_QCzAsgRwqzCuDrjN")
         }
        // 参数按实际类型匹配，传入子类实例时也能找到声明为父类参数的方法。
        val method = type.methods.firstOrNull { candidate ->
            candidate.name == name && candidate.parameterCount == args.size &&
                args.indices.all { i -> candidate.parameterTypes[i].isInstance(args[i]) }
        } ?: throw NoSuchMethodException(name)
        return try {
            method.invoke(null, *args)
        } catch (error: InvocationTargetException) {
            throw error.targetException as? RuntimeException
                ?: RuntimeException(error.targetException)
        }
    }
}