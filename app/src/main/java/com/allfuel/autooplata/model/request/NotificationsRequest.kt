package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class NotificationsRequest(
    val account: String,
    val all: Int = 1,
    val dt_from: String = "2020-03-19 09:12:52",
    val max_count: Int = 1000,
    val emitent: Int = 100
)
