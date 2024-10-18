package com.allfuel.autooplata.fragments.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.databinding.FragmentUnknownUserBinding
import com.allfuel.autooplata.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UnknownUserFragment : Fragment() {
    private lateinit var binding: FragmentUnknownUserBinding

    private val model: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentUnknownUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.callBtn.setOnClickListener {
            model.pingUnregisteredUser(binding.phoneInput.editText!!.text.toString())
            findNavController().popBackStack()
        }
    }
}