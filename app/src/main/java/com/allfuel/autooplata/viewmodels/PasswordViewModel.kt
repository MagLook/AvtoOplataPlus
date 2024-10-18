package com.allfuel.autooplata.viewmodels

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PasswordViewModel @Inject constructor() : ViewModel() {
    enum class Action {
        ENTER_PASSWORD,
        SET_PASSWORD
    }

    lateinit var action: Action
}