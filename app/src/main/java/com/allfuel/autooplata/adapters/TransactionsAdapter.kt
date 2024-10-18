package com.allfuel.autooplata.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.ItemCardInfoBinding
import com.allfuel.autooplata.databinding.ItemTransactionBinding
import com.allfuel.autooplata.model.valueobjects.Card
import com.allfuel.autooplata.model.valueobjects.Transaction
import com.allfuel.autooplata.utils.format
import com.allfuel.autooplata.utils.splitByThree
import com.allfuel.autooplata.utils.toBalance
import java.text.SimpleDateFormat
import java.util.*

class TransactionsAdapter(
    var transactions: List<Transaction>,
    val card: Card,
    val onOpenInfo: () -> Unit,
    val onTxnClick: (Transaction) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    class ViewHolderInfo(val binding: ItemCardInfoBinding) : RecyclerView.ViewHolder(binding.root)
    class ViewHolder(val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return if (position == 0) 0 else 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            0 -> {
                ViewHolderInfo(
                    ItemCardInfoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }
            else -> {
                ViewHolder(
                    ItemTransactionBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder.itemViewType == 0) {
            holder as ViewHolderInfo

            val flowMonth = card.flowMonth
            val avgQuantity = flowMonth.quantity / 100.0 / 30
            val cost = flowMonth.cost / 100.0 / 30
            holder.binding.fuelText.text = "${cost.format(0)}₽ / ${avgQuantity.format(1)}Л"
            holder.binding.showInfoBtn.setOnClickListener {
                onOpenInfo()
            }

        } else {
            holder as ViewHolder
            val transaction = transactions[position - 1]
            holder.binding.fillWithData(transaction)
            holder.binding.root.setOnClickListener {
                onTxnClick(transaction)
            }
        }
    }

    override fun getItemCount() = transactions.size + 1

    companion object {
        fun ItemTransactionBinding.fillWithData(transaction: Transaction) {
            operationNameText.text = transaction.operation_name
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = format.parse(transaction.date)!!
            operationDateText.text =
                SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault()).format(date)

            val product = transaction.cheque?.firstOrNull()?.product_name
            productText.isVisible = product != null
            product?.let {
                productText.text = it
            }

            arrowImage.setImageResource(if (transaction.cost != null && transaction.cost < 0) R.drawable.ic_arrow_up else R.drawable.ic_arrow_down)

            costText.isVisible = transaction.cost != null
            transaction.cost?.let {
                costText.text = "${it.toBalance().splitByThree()} ₽"
            }

            quantityText.isVisible = transaction.quantity != null
            transaction.quantity?.let {
                quantityText.text = "${it.toBalance().splitByThree()} Л"
            }
        }
    }
}