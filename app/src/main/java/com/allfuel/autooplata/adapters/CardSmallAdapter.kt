package com.allfuel.autooplata.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.databinding.ItemCardListBinding
import com.allfuel.autooplata.model.valueobjects.Card
import com.allfuel.autooplata.utils.splitByThree

class CardSmallAdapter(private val cards: List<Card>, val onCLick: (Card) -> Unit) :
    RecyclerView.Adapter<CardSmallAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemCardListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCardListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val card = cards[position]
        with(holder.binding) {
            cardName.text = card.companyName
            cardNumber.text = "${card.number.toString().splitByThree()}"
            root.setOnClickListener {
                onCLick(card)
            }
        }
    }

    override fun getItemCount(): Int = cards.size
}