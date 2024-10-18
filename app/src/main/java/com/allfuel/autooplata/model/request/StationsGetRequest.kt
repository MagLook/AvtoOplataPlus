package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class StationsGetRequest(
    val filter: Any,
    val emitent: Int = 100
) {
    companion object {
        fun newInstance(
            groups: List<Int>?,
            services: List<Int>?,
            allowRub: Boolean,
            allowLtr: Boolean,
            allowWater: Boolean
        ): StationsGetRequest {
            val filter = hashMapOf<String, Any>(
                "state" to listOf(hashMapOf("equal" to listOf(0))),
                "latitude" to listOf(hashMapOf("unequal" to listOf(null))),
                "longitude" to listOf(hashMapOf("unequal" to listOf(null))),
                "emitent" to listOf(hashMapOf("equal" to listOf(1, 3)))
            )
            groups?.let {
                filter["group"] = hashMapOf("id" to listOf(hashMapOf("equal" to it)))
            }
            services?.let {
                filter["service"] = listOf(hashMapOf("equal" to it))
            }
            if (allowRub) {
                filter["allow_rub"] = 1
            }
            if (allowLtr) {
                filter["allow_ltr"] = 1
            }
            if (allowWater) {
                filter["type"] = listOf(hashMapOf("equal" to listOf(1)))
            }
            return StationsGetRequest(filter = filter)
        }

        fun newAllInstance(): StationsGetRequest {
            val filter = hashMapOf<String, Any>()
            return StationsGetRequest(filter = filter)
        }
    }
}
