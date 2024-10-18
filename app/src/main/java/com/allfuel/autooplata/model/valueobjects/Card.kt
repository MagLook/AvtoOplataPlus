package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class Card(
    val emitent: Int,
    val id: Int,
    val company_id: Int,
    val number: Int,
    val state: Int,
    val purses: List<Purse>
) {
    var companyName = ""
    var flowMonth = FlowMonth()
    var transactions = mutableListOf<Transaction>()
}
