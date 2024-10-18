package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class StationService(
    val id: Int,
    val name: String,
    val shortname: String?,
    val price: List<Int>
)
