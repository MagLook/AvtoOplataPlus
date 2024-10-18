package com.allfuel.autooplata.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.adapters.CardSmallAdapter
import com.allfuel.autooplata.databinding.FragmentCardsBinding
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.model.valueobjects.Card
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CardsFragment : Fragment() {
    private lateinit var binding: FragmentCardsBinding

    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCardsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.PURSE)

        model.cardsInfoData.observe(viewLifecycleOwner) {
            updateRecycler(it)
        }

        binding.receiptsBtn.setOnClickListener {
            findNavController().navigate(R.id.receipts_fragment)
        }

        binding.supportBtn.setOnClickListener {

        }
    }

    private fun updateRecycler(cards: List<Card>) {
        binding.developLayout.isVisible = cards.isEmpty()
        binding.recycler.adapter = CardSmallAdapter(cards) {
            model.selectedCardDetail = it
            findNavController().navigate(R.id.card_detail_fragment)
        }
    }
}