package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class Limit(
    val type: Int,
    val name: String,
    val base: LimitBase,
    val limit: Int,
    val rest: Int
)
