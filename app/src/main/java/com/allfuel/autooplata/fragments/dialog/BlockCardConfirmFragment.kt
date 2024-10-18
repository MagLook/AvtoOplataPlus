package com.allfuel.autooplata.fragments.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.databinding.FragmentBlockCardConfirmBinding
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BlockCardConfirmFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentBlockCardConfirmBinding
    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBlockCardConfirmBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val card = model.cardsInfoData.value!![model.selectedCard]

        binding.yesBtn.setOnClickListener {
            findNavController().popBackStack()
            model.lockCard(card.number)
        }
        binding.noBtn.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}