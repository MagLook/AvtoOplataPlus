package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class DriverCardsRequest(
    val phone: String,
    val emitent: Int = 100
)
