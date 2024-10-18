package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class TransactionsRequest(
    val filter: Any,
    val emitent: Int = 100,
    val calc: Int = 0,
    val max: Int = -20
) {
    companion object {
        fun newInstance(number: String): TransactionsRequest {
            val filter = hashMapOf(
                "card" to hashMapOf(
                    "number" to listOf(
                        hashMapOf("equal" to listOf(number))
                    )
                ),
                "operation" to listOf(
                    hashMapOf(
                        "unequal" to listOf(
                            500,
                            501,
                            502,
                            503,
                            550,
                            551,
                            552,
                            553,
                            554,
                            555,
                            556,
                            557
                        )
                    )
                )
            )
            return TransactionsRequest(filter = filter)
        }
    }
}
