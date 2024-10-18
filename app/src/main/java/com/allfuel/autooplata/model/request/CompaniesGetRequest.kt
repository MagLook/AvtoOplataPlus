package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class CompaniesGetRequest(
    val filter: Any,
    val emitent: Int = 100
) {
    companion object {
        fun newInstance(id: Int): CompaniesGetRequest {
            val filter = hashMapOf(
                "id" to listOf(
                    hashMapOf("equal" to listOf(id.toString()))
                )
            )
            return CompaniesGetRequest(filter = filter)
        }
    }
}
