package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class BaseRequest(
    val method: String,
    val params: Any,
    val jsonrpc: String = "2.0",
    val id: Int = 0
)
