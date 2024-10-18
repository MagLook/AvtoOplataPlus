package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.StationGroup

@Keep
data class StationGroupsResponse(
    override val result: List<StationGroup>
) : BaseResponse()
