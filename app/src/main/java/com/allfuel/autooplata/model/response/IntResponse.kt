package com.allfuel.autooplata.model.response

import androidx.annotation.Keep

@Keep
data class IntResponse(
    override val result: Int
) : BaseResponse()
