package com.support.playlib.netcore.data

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
open class CoreObjectEntity<T>(@SerializedName("result") var data: T?) :
    CoreEntity(0, "Something went wrong", "Something went wrong") {
    class Error<T>(errorCode: Int, errorMessage: String, data: T?) : CoreObjectEntity<T>(data) {
        init {
            message = errorMessage
            code = errorCode
        }
    }
}
