package com.allfuel.autooplata.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.ItemFuelTypeBinding
import com.allfuel.autooplata.model.valueobjects.Good

class FuelAdapter(private val fuels: List<Good>) :
    RecyclerView.Adapter<FuelAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemFuelTypeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemFuelTypeBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val fuel = fuels[position]
        with(holder.binding) {
            checkbox.setImageResource(if (fuel.isChecked) R.drawable.ic_box_checked else R.drawable.ic_box_unchecked)
            name.text = fuel.shortname ?: fuel.name

            root.setOnClickListener {
                fuel.isChecked = !fuel.isChecked
                checkbox.setImageResource(if (fuel.isChecked) R.drawable.ic_box_checked else R.drawable.ic_box_unchecked)
            }
        }
    }

    override fun getItemCount() = fuels.size
}