package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.Card

@Keep
data class DriverCardsResponse(
    override val result: List<Card>
) : BaseResponse()