package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class StationGroup(
    val id: Int,
    val name: String,
    val main: StationGroup? = null
) {
    var isChecked = true
}