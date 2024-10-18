package com.allfuel.autooplata.utils

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.allfuel.autooplata.databinding.LayoutOkBtnBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun Context.showErrorAlert(message: String): AlertDialog =
    showDialog("Ошибка", message)

fun Context.showSuccessAlert(message: String): AlertDialog =
    showDialog("Успешно", message)

fun Context.showDialog(title: String, message: String, body: () -> Unit = {}): AlertDialog {
    val view = LayoutOkBtnBinding.inflate(LayoutInflater.from(this))
    val alert = MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setMessage(message)
        .setView(view.root)
        .show()
    view.okBtn.setOnClickListener {
        body()
        alert.cancel()
    }
    return alert
}
