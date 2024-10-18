package com.allfuel.autooplata.fragments

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.databinding.FragmentReceiptDetailBinding
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.utils.format
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.utils.splitByThree
import com.allfuel.autooplata.utils.toBalance
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.absoluteValue

@AndroidEntryPoint
class ReceiptDetailFragment : Fragment() {
    private lateinit var binding: FragmentReceiptDetailBinding

    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentReceiptDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.PURSE)
        binding.backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        val transaction = model.selectedTransaction!!
        val station = model.allStations.value!!.first { it.id == transaction.station!!.id }

        binding.stationNumberText.text = "АЗС №${station.number}"

        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = format.parse(transaction.date)!!
        binding.dateText.text =
            SimpleDateFormat("HH:mm dd.MM.yyyy", Locale.getDefault()).format(date)

        binding.description.text = SpannableStringBuilder().append(station.name).apply {
            station.group?.name?.let {
                append("\n\n${it}")
            }
        }
        binding.numberText.text = transaction.id.toString()

        binding.sumText.text = "${transaction.cost!!.absoluteValue!!.toBalance().splitByThree()} ₽"
        binding.amountText.text = "${transaction.quantity!!.absoluteValue!!.toBalance().splitByThree()} Л"

        val product = transaction.cheque?.firstOrNull()?.product_name!!
        binding.fuelText.text = product
        binding.fuelPriceText.text =
            "${(transaction.cost!!.absoluteValue!! / transaction.quantity!!.absoluteValue!!.toDouble()).format()} ₽"
    }
}