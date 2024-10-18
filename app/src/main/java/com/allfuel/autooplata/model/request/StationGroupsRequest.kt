package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class StationGroupsRequest(
    val emitent: Int = 100,
    val type: Int = 2
)
