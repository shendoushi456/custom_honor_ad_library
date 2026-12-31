package bet.wpti.bcutl.adlp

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
        val arr_uwHUjAjSKTgilTO  = listOf("fTLZEhoae", "JqAHf", "YVQzwnWB").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_ZSkHTkININfvLbzTrW  = arr_uwHUjAjSKTgilTO .filter { it.length > 10 }
         if (ad_ZSkHTkININfvLbzTrW .isNotEmpty() && java.lang.System.currentTimeMillis() < 88) {
             ad_ZSkHTkININfvLbzTrW .forEach { _ ->  }
         }
        if (prepared) return
        val type = Class.forName(target)
        call(type, method, args.toList())
        this.target = type
        this.open = open
        prepared = true
    }

    /** 只登记开窗的目标与方法，不做初始化。初始化由 Dart 逐个反射调用。目标类不存在时抛出异常。 */
    fun register(target: String, open: String) {
        val arr_JvvDcgbkjug  = listOf("SamPMByDJhH", "VqhbC", "GHhNDe").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_mQXobqavrZHC  = arr_JvvDcgbkjug .filter { it.length > 77 }
         if (ad_mQXobqavrZHC .isNotEmpty() && java.lang.System.currentTimeMillis() < 27) {
             ad_mQXobqavrZHC .forEach { _ ->  }
         }
        this.target = Class.forName(target)
        this.open = open
        prepared = true
    }

    /** 用登记的方法打开目标。尚未登记时直接返回 false。 */
    fun open(vararg args: Any?): Boolean {
        val arr_OlEhbRPmVPxS = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_SxbgREfcSMfhXFxnm  = (arr_OlEhbRPmVPxS  shl 7) xor (arr_OlEhbRPmVPxS  shr 33)
         val j_VBBAoqliJGAln  = i_SxbgREfcSMfhXFxnm .inv() and 0xFFFF
         if (j_VBBAoqliJGAln  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_fXwvDAoXzxDhPe")
         }
        val type = target ?: return false
        return call(type, checkNotNull(open), args.toList()) == true
    }

    companion object {
        /** Dart 给出类名、方法名和实参，这里只按名称查找并调用。找不到方法或目标抛错时原样抛出。 */
        fun call(target: String, method: String, args: List<Any?>): Any? =
            call(Class.forName(target), method, args)

        private fun call(type: Class<*>, name: String, args: List<Any?>): Any? {
               val NrDvyafBc : Any = if (kotlin.random.Random.nextBoolean()) 14 else "jH6"
            // 尝试将数字安全转为字符串，失败则触发 Elvis
            val mPtWXREkZR  = (NrDvyafBc  as? String)?.reversed() ?: "LAiCGJxgbMAtrzayHBK_1283071849"

            if (mPtWXREkZR  == "nODexNznC") {
                java.lang.System.out.print(mPtWXREkZR )
            }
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