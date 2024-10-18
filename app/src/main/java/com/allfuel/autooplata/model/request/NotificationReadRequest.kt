package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class NotificationReadRequest(
    val ids: List<Int>,
    val emitent: Int = 100
)
