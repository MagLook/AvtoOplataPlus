package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class BlockCardRequest(
    val card: Int,
    val emitent: Int = 100,
    val type: Int = 1,
    val note: String = ""
)
