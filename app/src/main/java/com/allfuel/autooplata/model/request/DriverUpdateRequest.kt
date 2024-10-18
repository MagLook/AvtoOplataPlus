package com.allfuel.autooplata.model.request

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.DriverInfo

@Keep
data class DriverUpdateRequest(
    val driver: DriverInfo,
    val company_id: Int,
    val emitent: Int = 100
)
