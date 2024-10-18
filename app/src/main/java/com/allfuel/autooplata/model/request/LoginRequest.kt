package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class LoginRequest(
    val username: String,
    val password: String
)
