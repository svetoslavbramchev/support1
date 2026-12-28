package com.support.play.module.foundation.netcore.payload

import com.google.gson.annotations.SerializedName

open class EnoraKitCoreListModel<T> internal constructor(@SerializedName("result") var data: MutableList<T>?) :
    EnoraKitCoreModel(0, "Something went wrong", "Something went wrong") {
    @SerializedName("current_page")
    val currentPage: Int = 0

    @SerializedName("total_records")
    val totalRecords: Int = 0

    @SerializedName("total_page")
    val totalPage: Int = 0

    class Error<T>(errorCode: Int, errorMessage: String, data: MutableList<T>?) :
        EnoraKitCoreListModel<T>(data) {
        init {
            message = errorMessage
            code = errorCode
        }
    }
}
