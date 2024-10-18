package com.allfuel.autooplata.model.response

import androidx.annotation.Keep

@Keep
data class ErrorResponse(
    override val result: Any? = null
) : BaseResponse()
