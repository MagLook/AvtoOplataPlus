package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.FlowData

@Keep
data class FlowMonthResponse(
    override val result: FlowData
) : BaseResponse()
