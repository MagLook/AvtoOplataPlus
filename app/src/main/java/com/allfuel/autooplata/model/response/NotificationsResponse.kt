package com.allfuel.autooplata.model.response

import androidx.annotation.Keep
import com.allfuel.autooplata.model.valueobjects.NotificationData

@Keep
data class NotificationsResponse(
    override val result: List<NotificationData>
) : BaseResponse()
