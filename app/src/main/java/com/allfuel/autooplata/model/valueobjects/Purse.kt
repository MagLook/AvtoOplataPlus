package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class Purse(
    val id: Int,
    val type: Int,
    val code: Int,
    val category: String,
    val product: List<Int>,
    val rest: Int?,
    val limits: List<Limit>?
) {
    var productString = mutableListOf<String>()
}
