package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class TransactionsResponseData(
    val transactions: List<Transaction>,
    val stations: List<Station>
)
