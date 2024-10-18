package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.Company

@Keep
data class CompaniesGetResponse(
    override val result: List<Company>
) : BaseResponse()
