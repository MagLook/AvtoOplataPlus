package com.allfuel.autooplata.utils

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doAfterTextChanged
import com.allfuel.autooplata.databinding.ItemCodeInputBinding

class CodeInputView(private val views: List<ItemCodeInputBinding>) {
    private val TAG = "CodeInputView"
    private var listener: (String) -> Unit = {}

    fun setOnCodeEnteredListener(body: (String) -> Unit) {
        listener = body
    }

    init {
        for (i in views) {
            i.editText.setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus) {
                    selectView()
                }
            }
            i.editText.doAfterTextChanged {
                if (it!!.isNotEmpty()) {
                    selectView()
                }
            }
        }
    }

    private fun selectView() {
        val view = getFirstBlank()
        if (view != null) {
            if (!view.editText.hasFocus()) {
                view.editText.requestFocus()
            }
            val imm = getImm()
            imm.showSoftInput(view.editText, InputMethodManager.SHOW_IMPLICIT)
        } else {
            //views.forEach { it.editText.clearFocus() }
            val imm = getImm()
            imm.hideSoftInputFromWindow(views.last().editText.windowToken, 0)
            views.last().editText.post {
                listener(getCode())
            }
        }
    }

    private fun getImm() =
        views.last().root.context!!.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    private fun getFirstBlank(): ItemCodeInputBinding? {
        for (i in views) {
            if (i.editText.text!!.toString().isEmpty()) {
                return i
            }
        }
        return null
    }

    private fun getCode(): String {
        var s = ""
        for (i in views) {
            s += i.editText.text!!.toString()
        }
        return s
    }

    fun clearCode() {
        for (i in views) {
            i.editText.setText("")
            i.editText.clearFocus()
        }
        val imm = getImm()
        imm.hideSoftInputFromWindow(views.last().editText.windowToken, 0)
    }
}