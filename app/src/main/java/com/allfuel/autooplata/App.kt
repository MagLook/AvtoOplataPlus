package com.allfuel.autooplata

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.allfuel.autooplata.db.LocalDatabase
import com.google.firebase.FirebaseApp
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class App: Application() {
    @Inject
    lateinit var localDatabase: LocalDatabase

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        MapKitFactory.setApiKey("f6aa4ff7-a278-4c55-aa58-047db0f6426d")

        localDatabase.getTheme()?.let {
            if (it == "night") {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }
}