package com.allfuel.autooplata.fragments.payment

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentOrderCreationBinding
import com.allfuel.autooplata.databinding.ItemServiceBinding
import com.allfuel.autooplata.model.valueobjects.AdapterService
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.format
import com.allfuel.autooplata.utils.hideKeyboard
import com.allfuel.autooplata.utils.onActionDone
import com.allfuel.autooplata.utils.showKeyboard
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.floor

@AndroidEntryPoint
class OrderCreationFragment : Fragment() {
    private val TAG = "OrderCreationFragment"
    private lateinit var binding: FragmentOrderCreationBinding

    private val model: MainViewModel by activityViewModels()
    private val services = mutableListOf<ItemServiceBinding>()
    private var selectedService: AdapterService? = null

    @Inject
    lateinit var repository: Repository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOrderCreationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadStation()
    }

    private fun loadStation() {
        binding.loadContent.isVisible = true
        binding.errorContent.isVisible = false
        viewLifecycleOwner.lifecycleScope.launch {
            val adapterStation = repository.getAdapterStation(model.selectedStation)
            Log.d(TAG, "onViewCreated: $adapterStation")
            if (adapterStation == null) {
                binding.errorContent.isVisible = true
                binding.okBtn.setOnClickListener {
                    loadStation()
                }
            } else {
                binding.loadContent.isVisible = false
                model.selectedAdapterStation = adapterStation
                initMainContent()
            }
        }
    }

    private fun initMainContent() {
        binding.backBtn.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.back2Btn.setOnClickListener {
            findNavController().popBackStack()
        }
        val station = model.selectedAdapterStation

        binding.stationNumberText.text = "АЗС №${station.id}"
        binding.description.text = SpannableStringBuilder().append(station.name).apply {
            append("\n\n${station.address}")
        }

        binding.fuelFlow.referencedIds?.forEach { id ->
            val v = binding.rootLayout.findViewById<View>(id)
            binding.rootLayout.removeView(v)
            binding.fuelFlow.removeView(v)
        }

        for (service in model.selectedAdapterStation.services) {
            val name = service.name
            val serviceView = ItemServiceBinding.inflate(LayoutInflater.from(requireContext()))

            services.add(serviceView)
            val serviceNameParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
            serviceView.text.text = name
            serviceView.root.layoutParams = serviceNameParams
            serviceView.root.id = View.generateViewId()

            binding.rootLayout.addView(serviceView.root)

            val constraintSet = ConstraintSet()
            constraintSet.clone(binding.root)
            constraintSet.connect(
                serviceView.root.id,
                ConstraintSet.TOP,
                binding.root.id,
                ConstraintSet.TOP,
                0
            )
            constraintSet.connect(
                serviceView.root.id,
                ConstraintSet.START,
                binding.root.id,
                ConstraintSet.START,
                0
            )
            constraintSet.applyTo(binding.root)

            binding.fuelFlow.addView(serviceView.root)
            serviceView.root.setOnClickListener {
                checkService(serviceView)
            }
        }

        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.service_inactive)
        val activeColor = ContextCompat.getColor(requireContext(), R.color.primary)

        binding.sumInputCard.strokeColor = inactiveColor
        binding.amountInputCard.strokeColor = inactiveColor

        binding.sumInput.setOnFocusChangeListener { v, hasFocus ->
            binding.sumInputCard.strokeColor = if (hasFocus) activeColor else inactiveColor
            if (hasFocus) {
                requireActivity().showKeyboard()
                if (binding.sumInput.text.toString() == "0") {
                    binding.sumInput.setText("")
                }
            } else {
                if (binding.sumInput.text.toString() == "") {
                    binding.sumInput.setText("0")
                }
            }
        }
        binding.sumInput.onActionDone {
            binding.sumInput.clearFocus()
            binding.sumInput.hideKeyboard()
            val newSum = binding.sumInput.text.toString().toDoubleOrNull() ?: 0.0
            updateSum(newSum)
        }
        binding.sumInput.setOnEditTextImeBackListener { ctrl, text ->
            binding.sumInput.clearFocus()
            binding.sumInput.hideKeyboard()
            val newSum = binding.sumInput.text.toString().toDoubleOrNull() ?: 0.0
            updateSum(newSum)
        }
        binding.sumInputCard.setOnClickListener {
            binding.sumInput.requestFocus()
        }

        var prevAmount = 0.0
        binding.amountInput.addTextChangedListener {
            val newAmount = it!!.toString().toDoubleOrNull() ?: 0.0
            if (newAmount != prevAmount) {
                prevAmount = newAmount
                updateAmount(newAmount)
            }
        }
        binding.amountInput.setOnFocusChangeListener { v, hasFocus ->
            binding.amountInputCard.strokeColor = if (hasFocus) activeColor else inactiveColor
            if (hasFocus) {
                requireActivity().showKeyboard()
                if (binding.amountInput.text.toString() == "0") {
                    binding.amountInput.setText("")
                }
            } else {
                if (binding.amountInput.text.toString() == "") {
                    binding.amountInput.setText("0")
                }
            }
        }
        binding.amountInput.onActionDone {
            binding.amountInput.clearFocus()
            binding.amountInput.hideKeyboard()
        }
        binding.amountInputCard.setOnClickListener {
            binding.amountInput.requestFocus()
        }

        binding.nextBtn.setOnClickListener {
            val amount = binding.amountInput.text.toString().toDoubleOrNull() ?: 0.0
            if (selectedService != null && amount != 0.0) {
                model.selectedAdapterService = selectedService!!
                model.selectedAmount = amount
                findNavController().navigate(R.id.auto_payment_fragment)
            }
        }
        binding.nextBtn.isEnabled = false
        binding.amountLayout.isVisible = false
    }

    private fun updateAmount(amount: Double) {
        if (selectedService != null) {
            val price = amount * selectedService!!.price
            val priceStr = price.format(2)
            binding.sumInput.setText(priceStr)
            binding.sumInput.setSelection(priceStr.length)
        }
    }

    private fun updateSum(sum: Double) {
        if (selectedService != null) {
            val amount = floor(((sum / selectedService!!.price) * 100)).toInt() / 100.0
            val amountStr = amount.format(2)
            binding.amountInput.setText(amountStr)
            binding.amountInput.setSelection(amountStr.length)
        }
    }

    private fun checkService(service: ItemServiceBinding) {
        val name = service.text.text.toString()
        val id =
            model.selectedAdapterStation.services.first { it.name == name }
        selectedService = id
        binding.nextBtn.isEnabled = true
        binding.amountLayout.isVisible = true
        updateAmount(0.0)
        updateSum(0.0)

        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.service_inactive)
        val activeColor = ContextCompat.getColor(requireContext(), R.color.primary)

        services.forEach {
            it.card.setCardBackgroundColor(if (it == service) activeColor else inactiveColor)
            it.text.setTextColor(if (it == service) Color.WHITE else Color.BLACK)
        }
    }
}