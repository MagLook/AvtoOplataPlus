package com.allfuel.autooplata.model.valueobjects

import androidx.annotation.Keep

@Keep
data class Good(
    val id: Int,
    val name: String,
    val shortname: String?
) {
    var isChecked = true
}
