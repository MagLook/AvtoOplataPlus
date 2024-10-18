package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class Station(
    val id: Int,
    val emitent: Emitent,
    val origin_id: String,
    val name: String,
    val address: Address,
    val group: StationGroup?,
    val services: List<StationService>?,
    val number: Int,
    val state: StationState
)
