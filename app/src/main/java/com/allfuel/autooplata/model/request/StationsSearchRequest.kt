package com.allfuel.autooplata.model.request

import androidx.annotation.Keep

@Keep
data class StationsSearchRequest(
    val filter: Any,
    val emitent: Int = 100
) {
    companion object {
        fun newInstance(
            query: String,
            services: List<Int>,
        ): StationsSearchRequest {
            val allFilter = mutableListOf<Any>()

            query.toIntOrNull()?.let { number ->
                allFilter.add(
                    hashMapOf<String, Any>(
                        "state" to listOf(hashMapOf("equal" to listOf(0))),
                        "latitude" to listOf(hashMapOf("unequal" to listOf(null))),
                        "longitude" to listOf(hashMapOf("unequal" to listOf(null))),
                        "number" to listOf(hashMapOf("equal" to listOf(number))),
                        "service" to listOf(hashMapOf("equal" to services)),
                        "emitent" to listOf(hashMapOf("equal" to listOf(1, 3)))
                    )
                )
            }

            allFilter.add(
                hashMapOf<String, Any>(
                    "state" to listOf(hashMapOf("equal" to listOf(0))),
                    "latitude" to listOf(hashMapOf("unequal" to listOf(null))),
                    "longitude" to listOf(hashMapOf("unequal" to listOf(null))),
                    "address" to listOf(
                        hashMapOf(
                            "equal" to listOf(
                                "[%]${
                                    query.split(" ").joinToString("[%]")
                                }[%]"
                            )
                        )
                    ),
                    "service" to listOf(hashMapOf("equal" to services)),
                    "emitent" to listOf(hashMapOf("equal" to listOf(1, 3)))
                )
            )

            allFilter.add(
                hashMapOf<String, Any>(
                    "state" to listOf(hashMapOf("equal" to listOf(0))),
                    "latitude" to listOf(hashMapOf("unequal" to listOf(null))),
                    "longitude" to listOf(hashMapOf("unequal" to listOf(null))),
                    "name" to listOf(
                        hashMapOf(
                            "equal" to listOf(
                                "[%]${
                                    query.split(" ").joinToString("[%]")
                                }[%]"
                            )
                        )
                    ),
                    "service" to listOf(hashMapOf("equal" to services)),
                    "emitent" to listOf(hashMapOf("equal" to listOf(1, 3)))
                )
            )

            return StationsSearchRequest(filter = allFilter)
        }
    }
}
