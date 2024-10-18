package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class AuthRequest(
    val phone: String,
    val reset: Int = 1,
    val emitent: Int = 100,
    val type: Int = 1
)
