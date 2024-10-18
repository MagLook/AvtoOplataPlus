package com.allfuel.autooplata.adapters

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.text.color
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.databinding.ItemCardBinding
import com.allfuel.autooplata.databinding.ItemGoodBinding
import com.allfuel.autooplata.model.valueobjects.Card
import com.allfuel.autooplata.utils.splitByThree
import com.allfuel.autooplata.utils.toBalance

class CardAdapter(private val cards: List<Card>) : RecyclerView.Adapter<CardAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCardBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val card = cards[position]
        val binding = holder.binding
        val purse = card.purses.first()

        binding.companyName.text = card.companyName
        binding.cardNumber.text = "№ ${card.number.toString().splitByThree()}"

        binding.goodsFlow.referencedIds?.forEach { id ->
            val v = binding.cardLayout.findViewById<View>(id)
            binding.cardLayout.removeView(v)
            binding.goodsFlow.removeView(v)
        }

        for (product in purse.productString) {
            val productView = ItemGoodBinding.inflate(LayoutInflater.from(binding.root.context))
            val serviceNameParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
            productView.root.text = product
            productView.root.layoutParams = serviceNameParams
            productView.root.id = View.generateViewId()

            binding.cardLayout.addView(productView.root)

            val constraintSet = ConstraintSet()
            constraintSet.clone(binding.root)
            constraintSet.connect(
                productView.root.id,
                ConstraintSet.TOP,
                binding.root.id,
                ConstraintSet.TOP,
                0
            )
            constraintSet.connect(
                productView.root.id,
                ConstraintSet.START,
                binding.root.id,
                ConstraintSet.START,
                0
            )
            constraintSet.applyTo(binding.root)

            binding.goodsFlow.addView(productView.root)
        }

        if (purse.rest != null) {
            binding.balance.text = "${purse.rest.toBalance().splitByThree()} ₽"
        } else {
            binding.balance.isVisible = false
        }

        val rubCard = purse.code == 0
        val dayLimit =
            purse.limits?.firstOrNull { l -> (l.base.id == 1 && rubCard || l.base.id == 0 && !rubCard) && l.name == "Суточный" }
        val monthLimit =
            purse.limits?.firstOrNull { l -> (l.base.id == 1 && rubCard || l.base.id == 0 && !rubCard) && l.name == "Месячный" }

        if (dayLimit != null) {
            val limitString = SpannableStringBuilder()
                .color(Color.parseColor("#979797")) {
                    append("${dayLimit.rest.toBalance().splitByThree()} / ")
                }.append("${dayLimit.limit.toBalance().splitByThree()} ").append(
                    if (dayLimit.base.name == "Рублевый") {
                        "₽"
                    } else {
                        "Л"
                    }
                )
            binding.dailyLimitText.text = limitString
        } else {
            binding.dailyLimitLayout.isVisible = false
        }

        if (monthLimit != null) {
            val limitString = SpannableStringBuilder()
                .color(Color.parseColor("#979797")) {
                    append("${monthLimit.rest.toBalance().splitByThree()} / ")
                }.append("${monthLimit.limit.toBalance().splitByThree()} ").append(
                    if (monthLimit.base.name == "Рублевый") {
                        "₽"
                    } else {
                        "Л"
                    }
                )
            binding.monthLimitText.text = limitString
        } else {
            binding.monthLimitLayout.isVisible = false
        }
    }

    override fun getItemCount() = cards.size
}