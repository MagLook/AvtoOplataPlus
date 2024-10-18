package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class FlowData(
    val flow_month: List<FlowMonth>
)
