package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.Station

@Keep
data class StationsGetResponse(
    override val result: List<Station>
) : BaseResponse()
