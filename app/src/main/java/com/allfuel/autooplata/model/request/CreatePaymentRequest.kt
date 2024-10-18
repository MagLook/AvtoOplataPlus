package com.allfuel.autooplata.model.request

import com.allfuel.autooplata.model.valueobjects.PayInfo
import com.allfuel.autooplata.model.valueobjects.Pos

data class CreatePaymentRequest(
    val payInfo: PayInfo,
    val pos: Pos,
    val orderId: String? = null,
    val date: String,
    val type: Int,
    val columnId: Int,
    val serviceId: String,
    val price: Int,
    val amount: Int,
    val typePlat: Int,
    val paid: Boolean
)