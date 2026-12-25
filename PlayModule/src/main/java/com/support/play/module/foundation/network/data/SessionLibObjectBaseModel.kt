package com.support.play.module.foundation.network.data

import com.google.gson.annotations.SerializedName

open class SessionLibObjectBaseModel<T> internal constructor(@SerializedName("result") var data: T?) :
    SessionLibBaseModel(0, "Something went wrong", "Something went wrong") {
    class Error<T>(errorCode: Int, errorMessage: String, data: T?) :
        SessionLibObjectBaseModel<T>(data) {
        init {
            message = errorMessage
            code = errorCode
        }
    }
}
