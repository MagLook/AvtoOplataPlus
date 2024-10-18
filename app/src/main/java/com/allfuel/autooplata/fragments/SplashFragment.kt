package com.allfuel.autooplata.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.NavGraphDirections
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentSplashBinding
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.viewmodels.PasswordViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : Fragment() {
    private lateinit var binding: FragmentSplashBinding

    private val passwordViewModel: PasswordViewModel by activityViewModels()

    @Inject
    lateinit var localDatabase: LocalDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            delay(1000L)
            if (localDatabase.isLoggedIn()) {
                if (localDatabase.getCode().isEmpty()) {
                    passwordViewModel.action = PasswordViewModel.Action.SET_PASSWORD
                    findNavController().navigate(NavGraphDirections.startPasswordFragmentClear())
                } else if (localDatabase.isUsePassword()) {
                    passwordViewModel.action = PasswordViewModel.Action.ENTER_PASSWORD
                    findNavController().navigate(NavGraphDirections.startPasswordFragmentClear())
                } else {
                    findNavController().navigate(NavGraphDirections.startMapFragmentClear())
                }
            } else {
                findNavController().popBackStack()
                findNavController().navigate(R.id.auth_fragment)
            }
        }
    }
}