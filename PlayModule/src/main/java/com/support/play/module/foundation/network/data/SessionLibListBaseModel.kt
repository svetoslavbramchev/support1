package com.support.play.module.foundation.network.data

import com.google.gson.annotations.SerializedName

open class SessionLibListBaseModel<T> internal constructor(@SerializedName("result") var data: MutableList<T>?) :
    SessionLibBaseModel(0, "Something went wrong", "Something went wrong") {
    @SerializedName("current_page")
    val currentPage: Int = 0

    @SerializedName("total_records")
    val totalRecords: Int = 0

    @SerializedName("total_page")
    val totalPage: Int = 0

    class Error<T>(errorCode: Int, errorMessage: String, data: MutableList<T>?) :
        SessionLibListBaseModel<T>(data) {
        init {
            message = errorMessage
            code = errorCode
        }
    }
}
