package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class Transaction(
    val id: Int,
    val date: String,
    val operation_name: String,
    val quantity: Int?,
    val cost: Int?,
    val cheque: List<TransactionCheque>?,
    val station: ShortStation?
)
