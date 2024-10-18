package com.allfuel.autooplata.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.allfuel.autooplata.databinding.FragmentCardLockBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CardLockFragment : Fragment() {
    private lateinit var binding: FragmentCardLockBinding
    private val args: CardLockFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCardLockBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.icBack.setOnClickListener {
            findNavController().popBackStack()
        }

        if (args.locked) {
            binding.title.text = "Карта\nзаблокирована"
        } else {
            binding.title.text = "Карта\nразблокирована"
        }
    }
}