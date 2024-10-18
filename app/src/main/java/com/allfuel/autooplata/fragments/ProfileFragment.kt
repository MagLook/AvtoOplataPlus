package com.allfuel.autooplata.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.MainActivity
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentProfileBinding
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.allfuel.autooplata.viewmodels.PasswordViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private val TAG = "ProfileFragment"
    private lateinit var binding: FragmentProfileBinding

    @Inject
    lateinit var repository: Repository

    private val model: MainViewModel by activityViewModels()
    private val passwordModel: PasswordViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.PROFILE)

        binding.phoneText.text = model.driverInfoData.value!!.mobile

        binding.pinLayout.setOnClickListener {
            passwordModel.action = PasswordViewModel.Action.SET_PASSWORD
            findNavController().navigate(R.id.password_fragment)
        }

        binding.icSignOut.setOnClickListener {
            repository.logOut()
            startActivity(Intent(requireContext(), MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
            requireActivity().finish()
        }

        binding.receiptsLayout.setOnClickListener {
            findNavController().navigate(R.id.receipts_fragment)
        }
    }
}