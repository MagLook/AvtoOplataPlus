package com.allfuel.autooplata.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.model.response.AuthConfirmResponse
import com.allfuel.autooplata.model.response.IntResponse
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.SingleLiveEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: Repository,
    private val localDatabase: LocalDatabase
) : ViewModel() {

    val openUnknownFragment: MutableLiveData<Unit> = SingleLiveEvent()
    val openCodeFragment: MutableLiveData<Unit> = SingleLiveEvent()
    val onAuthenticated: MutableLiveData<Unit> = SingleLiveEvent()
    val onError: MutableLiveData<String> = SingleLiveEvent()

    var phone: String = ""

    fun auth(phone: String, type: Int) {
        this.phone = phone
        viewModelScope.launch {
            val res = repository.personAuth(phone, type)
            if (res.error == null && res is IntResponse) {
                if (res.result == 1) {
                    localDatabase.setLoggedIn(true)
                    localDatabase.setPhone(phone)
                    (onAuthenticated as SingleLiveEvent).call()
                } else {
                    (openCodeFragment as SingleLiveEvent).call()
                }
            } else {
                if (res.error!!.code == 197) {
                    (openUnknownFragment as SingleLiveEvent).call()
                } else {
                    onError.value = res.error!!.message
                }
            }
        }
    }

    fun pingUnregisteredUser(phone: String) {
        viewModelScope.launch {
            repository.sendServiceMessage(phone)
        }
    }

    fun confirmCode(code: String) {
        viewModelScope.launch {
            val res = repository.personAuthConfirm(code, phone)
            if (res.error == null && res is AuthConfirmResponse) {
                if (res.result == 1) {
                    localDatabase.setLoggedIn(true)
                    localDatabase.setPhone(phone)
                    (onAuthenticated as SingleLiveEvent).call()
                }
            } else {
                onError.value = res.error!!.message
            }
        }
    }
}