package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class FlowMonthRequest(
    val number: Int,
    val emitent: Int = 100
)
