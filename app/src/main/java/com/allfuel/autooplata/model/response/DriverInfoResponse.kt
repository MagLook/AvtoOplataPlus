package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.DriverInfo

@Keep
data class DriverInfoResponse(
    override val result: List<DriverInfo>
) : BaseResponse()
