package com.allfuel.autooplata.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.adapters.CardSelectAdapter
import com.allfuel.autooplata.databinding.FragmentSelectCardBinding
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SelectCardFragment : Fragment() {
    private lateinit var binding: FragmentSelectCardBinding

    private val model: MainViewModel by activityViewModels()
    private var adapter: CardSelectAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSelectCardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.back2Btn.setOnClickListener {
            findNavController().popBackStack()
        }

        model.cardsInfoData.observe(viewLifecycleOwner) {
            adapter = CardSelectAdapter(it)
            binding.recycler.adapter = adapter

            if (it.size == 1) {
                model.selectedPaymentCard = it.first()
                findNavController().popBackStack()
                //findNavController().navigate(R.id.web_payment_fragment)
                findNavController().navigate(R.id.order_creation_fragment)
            }
        }

        binding.nextBtn.setOnClickListener {
            adapter?.selectedCard?.let {
                model.selectedPaymentCard = it
                findNavController().popBackStack()
                //findNavController().navigate(R.id.web_payment_fragment)
                findNavController().navigate(R.id.order_creation_fragment)
            }
        }
    }
}