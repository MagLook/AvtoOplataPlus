package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class AuthConfirmRequest(
    val phone: String,
    val code: String,
    val emitent: Int = 100
)
