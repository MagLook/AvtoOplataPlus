package com.allfuel.autooplata.utils

import android.content.res.Resources
import android.util.TypedValue

fun Int.toBalance() = (this / 100.0).format()

fun Double.format(digits: Int = 2) =
    "%.${digits}f".format(this).replace(",", ".").removeTrailingZeros()

fun Double.round(digits: Int = 2) =
    format(digits).toDoubleOrNull() ?: this

fun String.removeTrailingZeros(): String {
    return if (!contains(".")) {
        this
    } else {
        replace("0*$".toRegex(), "").replace("\\.$".toRegex(), "")
    }
}

fun String.splitByThree(): String {
    val rev = reversed().filter { it in "0123456789." }
    var startIndex = rev.indexOfFirst { it == '.' }
    if (startIndex == -1) {
        startIndex = 0
    } else {
        startIndex += 1
    }

    val list = mutableListOf<String>()
    var index = startIndex

    while (index < rev.length) {
        list.add(rev.substring(index, (index + 3).coerceAtMost(rev.length)))
        index += 3
    }
    var start = ""
    if (startIndex != 0) {
        start = rev.substring(0, startIndex)
    }
    var res = (start + list.joinToString(" ")).reversed()
    if (this[0] == '-') {
        res = "-$res"
    }
    return res
}

val Number.toPx
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this.toFloat(),
        Resources.getSystem().displayMetrics
    )