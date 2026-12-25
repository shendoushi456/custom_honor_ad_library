package com.qnd.safe

import android.content.Intent
import android.speech.RecognitionService

/**
 * 原生跳转能力在运行时绑定的占位服务。组件在清单里默认停用，由原生能力初始化时启用。
 * 这里不处理任何业务，只保证系统能够创建这个服务。
 */

class ONB : RecognitionService() {
    override fun onCreate() {
        super.onCreate()
    }

    override fun onStartListening(recognizerIntent: Intent?, listener: Callback?) {
    }

    override fun onCancel(listener: Callback?) {
    }

    override fun onStopListening(listener: Callback?) {
    }
}
