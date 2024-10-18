package com.allfuel.autooplata.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.allfuel.autooplata.R
import com.allfuel.autooplata.adapters.FuelAdapter
import com.allfuel.autooplata.databinding.FragmentFilterBinding
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.model.valueobjects.ServiceType
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FilterFragment : Fragment() {
    private lateinit var binding: FragmentFilterBinding

    private val model: MainViewModel by activityViewModels()

    @Inject
    lateinit var repository: Repository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.MAP)
        binding.resetText.setOnClickListener {
            model.resetStationsFilter()
            updateUi()
        }
        updateUi()
    }

    private fun updateUi() {
        binding.fuelRecycler.layoutManager =
            GridLayoutManager(requireContext(), 2, GridLayoutManager.VERTICAL, false)
        binding.fuelRecycler.adapter = FuelAdapter(model.filter.services)

        binding.showBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.filterAzsCard.setOnClickListener {
            model.filter.serviceType = ServiceType.AZS
            updateServicesCards()
        }
        binding.filterWashCard.setOnClickListener {
            showDevelopLayout("Мойка")
//            model.filter.serviceType = ServiceType.WASH
//            updateServicesCards()
        }
        binding.filterParkingCard.setOnClickListener {
            showDevelopLayout("Парковка")
//            model.filter.serviceType = ServiceType.PARKING
//            updateServicesCards()
        }
        binding.filterServiceCard.setOnClickListener {
            showDevelopLayout("Сервис")
//            model.filter.serviceType = ServiceType.SERVICE
//            updateServicesCards()
        }
        updateServicesCards()
    }

    private fun showDevelopLayout(message: String) {
        val text = "Раздел \"${message}\" находится на стадии разработки"
        binding.developText.text = text
        binding.developLayout.isVisible = true
        binding.closeBtn.setOnClickListener {
            binding.developLayout.isVisible = false
        }
    }

    private fun updateServicesCards() {
        val inactiveColor = Color.WHITE
        val activeColor = ContextCompat.getColor(requireContext(), R.color.primary)

        binding.filterAzsCard.setCardBackgroundColor(if (model.filter.serviceType == ServiceType.AZS) activeColor else inactiveColor)
        binding.filterWashCard.setCardBackgroundColor(if (model.filter.serviceType == ServiceType.WASH) activeColor else inactiveColor)
        binding.filterParkingCard.setCardBackgroundColor(if (model.filter.serviceType == ServiceType.PARKING) activeColor else inactiveColor)
        binding.filterServiceCard.setCardBackgroundColor(if (model.filter.serviceType == ServiceType.SERVICE) activeColor else inactiveColor)

        binding.filterAzsText.setTextColor(if (model.filter.serviceType == ServiceType.AZS) Color.WHITE else Color.BLACK)
        binding.filterWashText.setTextColor(if (model.filter.serviceType == ServiceType.WASH) Color.WHITE else Color.BLACK)
        binding.filterParkingText.setTextColor(if (model.filter.serviceType == ServiceType.PARKING) Color.WHITE else Color.BLACK)
        binding.filterServiceText.setTextColor(if (model.filter.serviceType == ServiceType.SERVICE) Color.WHITE else Color.BLACK)
    }
}