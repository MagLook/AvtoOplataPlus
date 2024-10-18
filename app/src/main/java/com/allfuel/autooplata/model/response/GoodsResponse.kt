package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.Good

@Keep
data class GoodsResponse(
    override val result: List<Good>
) : BaseResponse()