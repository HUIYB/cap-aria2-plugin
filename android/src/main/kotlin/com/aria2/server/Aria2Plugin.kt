package com.aria2.server

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.PluginMethod

@CapacitorPlugin(name = "Aria2")
class Aria2Plugin : Plugin() {

    private val manager = Aria2()
    override fun load() {
        super.load()
        manager.load(context)
    }
    @PluginMethod
    fun start(call: PluginCall){
        manager.start(context,call)
    }
    @PluginMethod
    fun echo(call: PluginCall) {
        val value = call.getString("value")

        val ret = JSObject().apply {
            put("value", manager.echo(value))
        }
        call.resolve(ret)
    }
}
