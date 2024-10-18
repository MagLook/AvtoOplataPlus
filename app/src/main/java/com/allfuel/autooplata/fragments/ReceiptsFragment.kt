package com.allfuel.autooplata.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.adapters.ReceiptsAdapter
import com.allfuel.autooplata.databinding.FragmentReceiptsBinding
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReceiptsFragment : Fragment() {
    private lateinit var binding: FragmentReceiptsBinding

    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentReceiptsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.PURSE)

        binding.backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        val transactions =
            (model.cardsInfoData.value ?: emptyList()).map { it.transactions }.flatten()
                .filter { transaction ->
                    (transaction.cost != null && transaction.cost < 0
                            && transaction.cheque?.firstOrNull()?.product_name != null) && transaction.quantity != null
                }

        binding.recycler.adapter = ReceiptsAdapter(transactions, model.allStations.value!!) {
            model.selectedTransaction = it
            findNavController().navigate(R.id.receipt_detail_fragment)
        }
    }
}