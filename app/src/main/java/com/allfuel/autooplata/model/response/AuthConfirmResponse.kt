package com.allfuel.autooplata.model.response

import androidx.annotation.Keep

@Keep
data class AuthConfirmResponse(
    override val result: Int
) : BaseResponse()
