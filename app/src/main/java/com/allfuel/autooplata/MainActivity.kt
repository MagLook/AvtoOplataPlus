package com.allfuel.autooplata

import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.allfuel.autooplata.databinding.ActivityMainBinding
import com.allfuel.autooplata.utils.showErrorAlert
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val model: MainViewModel by viewModels()
    private var isPressedBack = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navController = findNavController(R.id.nav_host_fragment)
        onBackPressedDispatcher.addCallback(this) {
            if (navController.previousBackStackEntry != null) {
                navController.popBackStack()
            } else {
                if (isPressedBack) {
                    finish()
                } else {
                    isPressedBack = true
                    Snackbar.make(
                        binding.root,
                        "Нажмите назад ещё раз, чтобы выйти.",
                        Snackbar.LENGTH_SHORT
                    ).show()
                    CoroutineScope(Dispatchers.IO).launch {
                        delay(3000L)
                        isPressedBack = false
                    }
                }
            }
        }

        model.onError.observe(this) {
            showErrorAlert(it)
        }
        model.onMessage.observe(this) {
            when (it) {
                MainViewModel.CARD_LOCKED_MESSAGE -> {
                    navController.navigate(NavGraphDirections.startCardLockFragment(true))
                }
                MainViewModel.CARD_UNLOCKED_MESSAGE -> {
                    navController.navigate(NavGraphDirections.startCardLockFragment(false))
                }
            }
        }
        model.onSupportMessageSent.observe(this) {
            navController.navigate(R.id.support_message_sent_fragment)
        }
    }
}