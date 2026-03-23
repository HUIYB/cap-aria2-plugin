package com.aria2.server

import android.content.Context
import android.util.Log
import com.getcapacitor.JSObject
import com.getcapacitor.PluginCall
import java.io.File

class Aria2 {
    private var aria2Process: Process? = null
    private lateinit var aria2Binary: File
    fun echo(value: String?): String? {
        Log.i("Echo", value ?: "null")

        return value
    }
    // 插件加载时自动提取 aria2c 二进制
    fun load(ctx: Context) {
        try {
            aria2Binary = File(ctx.applicationInfo.nativeLibraryDir, "libaria2c.so")

            if (!aria2Binary.exists()) {
                throw IllegalStateException("未找到 aria2")
            }
            aria2Binary.setExecutable(true)
        } catch (e: Exception) {
            Log.e("Aria2Plugin", "提取 aria2c 失败", e)
        }
    }

    fun start(ctx: Context,call: PluginCall) {
        try {
            if (aria2Process?.isAlive?:false) {
                call.resolve(JSObject().put("success", true).put("message", "已在运行"))
                return
            }

            // 支持从 JS 传入额外参数（可选）
            val args = call.getArray("args")?.toList<String>() ?: listOf(
                "--enable-rpc=true",
                "--rpc-listen-all=false",
                "--rpc-listen-port=6800",
                "--rpc-secret=aria2",   // ← 改成你自己的 secret
                "--dir=${ctx.getExternalFilesDir(null)?.absolutePath}/Downloads",
                "--continue=true",
                "--max-concurrent-downloads=10"
            )

            val pb = ProcessBuilder(aria2Binary.absolutePath)
                .apply {
                    command().addAll(args)
                    redirectErrorStream(true)
                }

            aria2Process = pb.start()

            // 后台读日志（可选，推送到 WebView）
            Thread {
                aria2Process?.inputStream?.bufferedReader()?.forEachLine { line ->
//                     可以用 bridge.triggerWindowJSEvent("aria2-log", line)
                    Log.i("Aria2",line)
                }
            }.start()

            call.resolve(JSObject().put("success", true).put("port", 6800))
        } catch (e: Exception) {
            call.reject("启动失败: ${e.message}")
            Log.e("Aria2Plugin","启动失败: ${e.message}")
        }
    }

    fun stop(call: PluginCall) {
        aria2Process?.destroyForcibly()
        aria2Process = null
        call.resolve(JSObject().put("success", true))
    }

    fun isRunning(call: PluginCall) {
        val running = aria2Process?.isAlive() ?: false
        call.resolve(JSObject().put("running", running))
    }
}
