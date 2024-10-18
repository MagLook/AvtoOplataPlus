package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class GoodsRequest(
    val name: String = "goods",
    val emitent: Int = 100
)
