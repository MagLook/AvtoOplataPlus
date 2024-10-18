package com.allfuel.autooplata.fragments.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.NavGraphDirections
import com.allfuel.autooplata.databinding.FragmentBiometricFirstBinding
import com.allfuel.autooplata.db.LocalDatabase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BiometricFirstFragment : Fragment() {
    private lateinit var binding: FragmentBiometricFirstBinding

    @Inject
    lateinit var localDatabase: LocalDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBiometricFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.yesBtn.setOnClickListener {
            localDatabase.setUseBiometric(true)
            findNavController().navigate(NavGraphDirections.startMapFragmentClear())
        }
        binding.noBtn.setOnClickListener {
            localDatabase.setUseBiometric(false)
            findNavController().navigate(NavGraphDirections.startMapFragmentClear())
        }
        localDatabase.setUseBiometric(false)
        findNavController().navigate(NavGraphDirections.startMapFragmentClear())
    }
}