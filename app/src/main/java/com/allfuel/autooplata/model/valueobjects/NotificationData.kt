package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class NotificationData(
    val id: Int,
    val header: String,
    val body: String,
    val read: Int,
    val dt: String
)
