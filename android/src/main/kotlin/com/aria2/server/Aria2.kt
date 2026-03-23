package com.aria2.server

import android.util.Log

class Aria2 {

    fun echo(value: String?): String? {
        Log.i("Echo", value ?: "null")

        return value
    }
}
