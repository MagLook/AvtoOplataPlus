package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class AuthData(
    val result: Int = 0,
    val code: String = ""
)
