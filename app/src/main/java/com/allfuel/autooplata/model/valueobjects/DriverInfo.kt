package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class DriverInfo(
    val first_name: String,
    val last_name: String,
    val email: String?,
    val mobile: String,
    val full_name: String,
    val company: Company
)
