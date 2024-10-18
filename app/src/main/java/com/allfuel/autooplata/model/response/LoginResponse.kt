package com.allfuel.autooplata.model.response

import androidx.annotation.Keep

@Keep
data class LoginResponse(
    override val result: String
) : BaseResponse()
