package com.allfuel.autooplata.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentSettingsBinding
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.repository.Repository.Companion.isDarkThemeOn
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.allfuel.autooplata.viewmodels.PasswordViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : Fragment() {
    private val TAG = "SettingsFragment"
    private lateinit var binding: FragmentSettingsBinding

    private val model: PasswordViewModel by activityViewModels()
    private val mainViewModel: MainViewModel by activityViewModels()

    @Inject
    lateinit var localDatabase: LocalDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.icBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.passwordChangeText.setOnClickListener {
            model.action = PasswordViewModel.Action.SET_PASSWORD
            findNavController().navigate(R.id.password_fragment)
        }

        binding.passwordSwitch.isChecked = localDatabase.isUsePassword()
        binding.passwordSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            localDatabase.setUsePassword(isChecked)
            if (!isChecked) {
                localDatabase.setUseBiometric(false)
                binding.biometricSwitch.isChecked = localDatabase.isUseBiometric()
            }
        }

        binding.biometricSwitch.isChecked = localDatabase.isUseBiometric()
        binding.biometricSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            localDatabase.setUseBiometric(isChecked)
            if (isChecked) {
                localDatabase.setUsePassword(true)
                binding.passwordSwitch.isChecked = localDatabase.isUsePassword()
            }
        }

        val theme = localDatabase.getTheme()
        binding.darkThemeSwitch.isChecked =
            theme == "night" || theme == null && requireContext().isDarkThemeOn()
        binding.darkThemeSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            localDatabase.setTheme(if (isChecked) "night" else "light")
        }
    }
}