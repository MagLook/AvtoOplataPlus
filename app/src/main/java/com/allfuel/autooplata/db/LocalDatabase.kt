package com.allfuel.autooplata.db

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject


class LocalDatabase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val TAG = "LocalDatabase"
    private val prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)

    fun isLoggedIn() = prefs.getBoolean("loggedIn", false)
    fun setLoggedIn(f: Boolean) {
        prefs.edit { putBoolean("loggedIn", f) }
    }

    fun getPhone() = prefs.getString("phone", "")!!
    fun setPhone(p: String) {
        prefs.edit { putString("phone", p) }
    }

    fun isUsePassword() = prefs.getBoolean("isUsePassword", true)
    fun setUsePassword(f: Boolean) {
        prefs.edit { putBoolean("isUsePassword", f) }
    }

    fun getTheme() = prefs.getString("theme", null)
    fun setTheme(theme: String) {
        prefs.edit { putString("theme", theme) }
    }

    fun isUseBiometric() = prefs.getBoolean("isUseBiometric", false)
    fun setUseBiometric(f: Boolean) {
        prefs.edit { putBoolean("isUseBiometric", f) }
    }

    fun setAccessToken(token: String) {
        Log.d(TAG, "setAccessToken: $token")
        prefs.edit { putString("accessToken", token) }
    }

    fun getAccessToken() = prefs.getString("accessToken", "")!!

    fun setCode(code: String) {
        prefs.edit { putString("code", code) }
    }

    fun getCode() = prefs.getString("code", "")!!

    fun setFavour(list: List<Int>) {
        prefs.edit { putString("favour", Gson().toJson(list)) }
    }

    fun getFavour(): List<Int> {
        return try {
            return Gson().fromJson(
                prefs.getString("favour", ""),
                object : TypeToken<List<Int>>() {}.type
            )
        } catch (e: Exception) {
            emptyList()
        }
    }
}