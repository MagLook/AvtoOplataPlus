package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class Address(
    val latitude: Double?,
    val longitude: Double?,
    val address: String
)
