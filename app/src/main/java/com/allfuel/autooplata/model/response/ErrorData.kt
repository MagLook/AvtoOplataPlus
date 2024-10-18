package com.allfuel.autooplata.model.response

import androidx.annotation.Keep

@Keep
data class ErrorData(
    val code: Int,
    val message: String
)
