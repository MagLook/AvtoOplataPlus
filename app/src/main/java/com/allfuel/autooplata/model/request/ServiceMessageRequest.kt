package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class ServiceMessageRequest(
    val emitent: Int = 100,
    val recipient: Int = 0,
    val type: Int = 11,
    val message: String
)
