package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.TransactionsResponseData

@Keep
data class TransactionsResponse(
    override val result: TransactionsResponseData
) : BaseResponse()
