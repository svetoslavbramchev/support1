package com.support.playlib.netcore.data

interface CoreResultCallback<T> {
    fun onSuccess(response: T)
    fun onError(message: String, code: Int, t: Throwable? = null)
}