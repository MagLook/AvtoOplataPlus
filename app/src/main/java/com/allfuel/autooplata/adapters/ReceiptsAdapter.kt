package com.allfuel.autooplata.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.databinding.ItemReceiptBinding
import com.allfuel.autooplata.model.valueobjects.Station
import com.allfuel.autooplata.model.valueobjects.Transaction
import java.text.SimpleDateFormat
import java.util.*

class ReceiptsAdapter(
    private val transactions: List<Transaction>,
    private val stations: List<Station>,
    val onClick: (Transaction) -> Unit
) : RecyclerView.Adapter<ReceiptsAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemReceiptBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemReceiptBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = transactions[position]
        with(holder.binding) {
            stations.firstOrNull { st -> st.id == item.station?.id }
                ?.let { station ->
                    stationNumberText.text = "АЗС №${station.number}"
                }

            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = format.parse(item.date)!!
            dateText.text =
                SimpleDateFormat("HH:mm dd.MM.yyyy", Locale.getDefault()).format(date)

            card.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun getItemCount(): Int = transactions.size
}