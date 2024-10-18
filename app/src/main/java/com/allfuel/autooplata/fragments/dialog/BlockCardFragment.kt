package com.allfuel.autooplata.fragments.dialog

import android.content.Context
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import androidx.core.text.bold
import androidx.core.text.color
import androidx.core.text.scale
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentBlockCardBinding
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.utils.splitByThree
import com.allfuel.autooplata.utils.toBalance
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BlockCardFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentBlockCardBinding
    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBlockCardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val card = model.cardsInfoData.value!![model.selectedCard]
        val purse = card.purses.first()

        val primaryColor = requireContext().resolveColorAttr(android.R.attr.textColorPrimary)
        val secondaryColor = requireContext().resolveColorAttr(android.R.attr.textColorSecondary)

        val text = SpannableStringBuilder()
            .color(primaryColor) { bold { append("Информация о карте\n") } }
            .append("\n")
            .color(secondaryColor) { scale(0.9f) { append("Карта оформлена на:\n") } }
            .color(primaryColor) { bold { append(card.companyName) } }.append("\n")
            .append("\n")
            .color(secondaryColor) { scale(0.9f) { append("№ карты: ") } }
            .color(primaryColor) { bold { append(card.number.toString().splitByThree()) } }
            .append("\n")
            .color(secondaryColor) { scale(0.9f) { append("Доступные виды топлива: ") } }
            .color(primaryColor) { bold { append(purse.productString.joinToString(", ")) } }
            .append("\n")

        val dayLimit1 =
            purse.limits?.firstOrNull { l -> l.base.id == 1 && l.name == "Суточный" }
        val dayLimit2 =
            purse.limits?.firstOrNull { l -> l.base.id == 0 && l.name == "Суточный" }
        val monthLimit1 =
            purse.limits?.firstOrNull { l -> l.base.id == 1 && l.name == "Месячный" }
        val monthLimit2 =
            purse.limits?.firstOrNull { l -> l.base.id == 0 && l.name == "Месячный" }

        if (dayLimit1 != null) {
            text.color(secondaryColor) { scale(0.9f) { append("Лимит суточный: ") } }
                .color(primaryColor) {
                    bold {
                        append(
                            "${
                                dayLimit1.rest.toBalance().splitByThree()
                            } / ${dayLimit1.limit.toBalance().splitByThree()} ₽"
                        )
                    }
                }.append("\n")
        }

        if (dayLimit2 != null) {
            text.color(secondaryColor) { scale(0.9f) { append("Лимит суточный: ") } }
                .color(primaryColor) {
                    bold {
                        append(
                            "${
                                dayLimit2.rest.toBalance().splitByThree()
                            } / ${dayLimit2.limit.toBalance().splitByThree()} Л"
                        )
                    }
                }.append("\n")
        }

        if (monthLimit1 != null) {
            text.color(secondaryColor) { scale(0.9f) { append("Лимит месячный: ") } }
                .color(primaryColor) {
                    bold {
                        append(
                            "${
                                monthLimit1.rest.toBalance().splitByThree()
                            } / ${monthLimit1.limit.toBalance().splitByThree()} ₽"
                        )
                    }
                }.append("\n")
        }

        if (monthLimit2 != null) {
            text.color(secondaryColor) { scale(0.9f) { append("Лимит месячный: ") } }
                .color(primaryColor) {
                    bold {
                        append(
                            "${
                                monthLimit2.rest.toBalance().splitByThree()
                            } / ${monthLimit2.limit.toBalance().splitByThree()} Л"
                        )
                    }
                }.append("\n")
        }

        if (purse.rest != null) {
            text.append("\n")
                .color(secondaryColor) { scale(0.9f) { append("Остаток: ") } }
                .color(primaryColor) {
                    bold {
                        append(
                            "${
                                purse.rest.toBalance().splitByThree()
                            } ₽"
                        )
                    }
                }
        }
        text.append("\n")
            .color(secondaryColor) { scale(0.9f) { append("Статус карты: ") } }
            .color(primaryColor) {
                bold {
                    append(
                        if (card.state == 0) "Действительна" else "Заблокирована"
                    )
                }
            }
        binding.text.text = text

        binding.blockBtn.isVisible = card.state == 0 || card.state == 26
        binding.blockBtn.text =
            if (card.state == 26) "Разблокировать карту" else "Заблокировать карту"

        binding.blockBtn.setOnClickListener {
            findNavController().popBackStack()
            if (card.state == 26) {
                model.unlockCard(card.number)
            } else {
                findNavController().navigate(R.id.block_card_confirm_fragment)
            }
        }
    }

    @ColorInt
    fun Context.resolveColorAttr(@AttrRes colorAttr: Int): Int {
        val resolvedAttr = resolveThemeAttr(colorAttr)
        val colorRes =
            if (resolvedAttr.resourceId != 0) resolvedAttr.resourceId else resolvedAttr.data
        return ContextCompat.getColor(this, colorRes)
    }

    private fun Context.resolveThemeAttr(@AttrRes attrRes: Int): TypedValue {
        val typedValue = TypedValue()
        theme.resolveAttribute(attrRes, typedValue, true)
        return typedValue
    }
}