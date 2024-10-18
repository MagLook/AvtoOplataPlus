package com.allfuel.autooplata.fragments.payment

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.NavGraphDirections
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentAutoPaymentBinding
import com.allfuel.autooplata.databinding.ItemServiceBinding
import com.allfuel.autooplata.model.request.CreatePaymentRequest
import com.allfuel.autooplata.model.valueobjects.PayInfo
import com.allfuel.autooplata.model.valueobjects.Pos
import com.allfuel.autooplata.model.valueobjects.Pump
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.format
import com.allfuel.autooplata.utils.splitByThree
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject


@AndroidEntryPoint
class AutoPaymentFragment : Fragment() {
    private lateinit var binding: FragmentAutoPaymentBinding

    private val model: MainViewModel by activityViewModels()

    private val pumps = mutableListOf<ItemServiceBinding>()
    private var selectedPump: Pump? = null

    @Inject
    lateinit var repository: Repository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAutoPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.back2Btn.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.backBtn.setOnClickListener {
            findNavController().navigate(NavGraphDirections.startMapFragmentClear())
        }

        val station = model.selectedAdapterStation
        binding.stationNumberText.text = "АЗС №${station.id}"
        binding.description.text = SpannableStringBuilder().append(station.name).apply {
            append("\n\n${station.address}")
        }
        binding.paymentDesc.text = model.selectedPaymentCard.companyName
        binding.cardNumber.text = "${model.selectedPaymentCard.number.toString().splitByThree()}"
        binding.fuelText.text = model.selectedAdapterService.name
        binding.fuelPriceText.text = model.selectedAdapterService.price.toString() + "₽"
        binding.amountText.text = "${model.selectedAmount}Л"
        binding.sumText.text =
            "${(model.selectedAmount * model.selectedAdapterService.price).format(2)}₽"


        binding.pumpFlow.referencedIds?.forEach { id ->
            val v = binding.rootLayout.findViewById<View>(id)
            binding.rootLayout.removeView(v)
            binding.pumpFlow.removeView(v)
        }

        for (pump in model.selectedAdapterStation.pumps) {
            val name = pump.number
            val serviceView = ItemServiceBinding.inflate(LayoutInflater.from(requireContext()))

            pumps.add(serviceView)
            val serviceNameParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
            serviceView.text.text = name.toString()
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

            binding.pumpFlow.addView(serviceView.root)
            serviceView.root.setOnClickListener {
                checkService(serviceView)
            }
        }

        binding.nextBtn.setOnClickListener {
            if (selectedPump != null) {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.getDefault())
                val formattedDate: String = sdf.format(Date())

                val paymentRequest = CreatePaymentRequest(
                    payInfo = PayInfo(
                        model.selectedPaymentCard.emitent,
                        model.selectedPaymentCard.number.toString()
                    ),
                    pos = Pos(
                        model.selectedAdapterStation.provider,
                        model.selectedAdapterStation.id
                    ),
                    date = formattedDate,
                    type = 1,
                    columnId = selectedPump!!.number,
                    serviceId = model.selectedAdapterService.extId,
                    price = (model.selectedAdapterService.price * 100).toInt(),
                    amount = (model.selectedAmount * 100).toInt(),
                    typePlat = 0,
                    paid = false
                )

                viewLifecycleOwner.lifecycleScope.launch {
                    binding.processLayout.isVisible = true
                    val res = repository.createPayment(paymentRequest)
                    binding.processLayout.isVisible = false
                    binding.doneLayout.isVisible = true
                    binding.resTitle.text =
                        res.message ?: "Ваш заказ принят.\nМожете заправляться "
                    binding.doneBtn.setOnClickListener {
                        findNavController().navigate(NavGraphDirections.startMapFragmentClear())
                    }
                }
            }
        }

        binding.nextBtn.isEnabled = false
    }

    private fun checkService(service: ItemServiceBinding) {
        val name = service.text.text.toString().toInt()
        val id =
            model.selectedAdapterStation.pumps.first { it.number == name }
        selectedPump = id
        binding.nextBtn.isEnabled = true

        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.service_inactive)
        val activeColor = ContextCompat.getColor(requireContext(), R.color.primary)

        pumps.forEach {
            it.card.setCardBackgroundColor(if (it == service) activeColor else inactiveColor)
            it.text.setTextColor(if (it == service) Color.WHITE else Color.BLACK)
        }
    }
}