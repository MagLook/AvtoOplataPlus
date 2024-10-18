package com.allfuel.autooplata.model.response

import androidx.annotation.Keep

@Keep
abstract class BaseResponse {
    val jsonrpc: String = "2.0"
    val id: Int = 0
    var error: ErrorData? = null
    abstract val result: Any?
}