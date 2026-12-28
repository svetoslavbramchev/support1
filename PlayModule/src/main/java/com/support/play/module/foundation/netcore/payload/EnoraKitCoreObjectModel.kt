package com.support.play.module.foundation.netcore.payload

import com.google.gson.annotations.SerializedName

open class EnoraKitCoreObjectModel<T> internal constructor(@SerializedName("result") var data: T?) :
    EnoraKitCoreModel(0, "Something went wrong", "Something went wrong") {
    class Error<T>(errorCode: Int, errorMessage: String, data: T?) :
        EnoraKitCoreObjectModel<T>(data) {
        init {
            message = errorMessage
            code = errorCode
        }
    }
}
