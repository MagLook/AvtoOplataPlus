package com.allfuel.autooplata.fragments

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.databinding.FragmentCardDetailBinding
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.utils.splitByThree
import com.allfuel.autooplata.utils.toBalance
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CardDetailFragment : Fragment() {
    private lateinit var binding: FragmentCardDetailBinding

    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCardDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.PURSE)
        binding.backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        updateUi()
        model.onUpdateSelectedCard.observe(viewLifecycleOwner) {
            updateUi()
        }
    }

    private fun updateUi() {
        val card = model.selectedCardDetail
        val purse = card.purses.first()

        binding.companyText.text = card.companyName
        binding.numberText.text = "${card.number.toString().splitByThree()}"

        if (purse.rest != null) {
            binding.balanceText.text = "${purse.rest.toBalance().splitByThree()} рублей"
        } else {
            binding.balanceLayout.isVisible = false
            binding.balanceLine.isVisible = false
        }

        val rubCard = purse.code == 0
        val dayLimit =
            purse.limits?.firstOrNull { l -> (l.base.id == 1 && rubCard || l.base.id == 0 && !rubCard) && l.name == "Суточный" }
        val monthLimit =
            purse.limits?.firstOrNull { l -> (l.base.id == 1 && rubCard || l.base.id == 0 && !rubCard) && l.name == "Месячный" }

        if (dayLimit != null) {
            val limitString = SpannableStringBuilder()
                .append("${dayLimit.limit.toBalance().splitByThree()} ").append(
                    if (dayLimit.base.name == "Рублевый") {
                        "рублей"
                    } else {
                        "литров"
                    }
                )
            binding.dayLimitText.text = limitString
        } else {
            binding.dayLimit.isVisible = false
            binding.dayLimitLine.isVisible = false
        }

        if (monthLimit != null) {
            val limitString = SpannableStringBuilder()
                .append("${monthLimit.limit.toBalance().splitByThree()} ").append(
                    if (monthLimit.base.name == "Рублевый") {
                        "рублей"
                    } else {
                        "литров"
                    }
                )
            binding.monthLimitText.text = limitString
        } else {
            binding.monthLimit.isVisible = false
            binding.monthLimitLine.isVisible = false
        }

        updateState(card.state)

        binding.lockBtn.setOnClickListener {
            if (card.state == 26) {
                model.unlockCard(card.number)
            } else {
                model.lockCard(card.number)
            }
        }
    }

    private fun updateState(state: Int) {
        binding.lockBtn.isVisible = state == 0 || state == 26
        binding.lockBtn.text =
            if (state == 26) "Разблокировать карту" else "Заблокировать карту"
        binding.statusText.text = if (state == 0) "Активная" else "Заблокированная"
    }
}