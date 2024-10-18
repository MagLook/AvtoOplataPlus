package com.allfuel.autooplata.model.valueobjects

data class AdapterStation(
    val pumps: List<Pump>,
    val provider: Int,
    val id: String,
    val services: List<AdapterService>,
    val name: String,
    val address: String
)
