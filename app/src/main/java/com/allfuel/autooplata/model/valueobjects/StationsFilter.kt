package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class StationsFilter(
    val groups: List<StationGroup>,
    val services: List<Good>,
    var waterStations: Boolean,
    var allowRub: Boolean,
    var allowLtr: Boolean,
    var bestPrice: Boolean,
    var nearStations: Boolean,
    var serviceType: ServiceType
) {
    fun getServicesInt(): List<Int> {
        return if (services.none { it.isChecked }) {
            services.map { it.id }
        } else {
            services.filter { it.isChecked }.map { it.id }
        }
    }
}
