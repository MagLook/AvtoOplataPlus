package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class DriverInfoRequest(
    val filter: Any,
    val emitent: Int = 100
) {
    companion object {
        fun newInstance(phone: String): DriverInfoRequest {
            val filter = hashMapOf(
                "driver" to hashMapOf(
                    "phone" to listOf(
                        hashMapOf("equal" to listOf(phone))
                    )
                )
            )
            return DriverInfoRequest(filter = filter)
        }
    }
}
