package com.allfuel.autooplata.fragments.dialog

import android.content.Context
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import androidx.core.text.bold
import androidx.core.text.color
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.adapters.TransactionsAdapter.Companion.fillWithData
import com.allfuel.autooplata.databinding.FragmentStationInfoBinding
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.format
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class StationInfoFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentStationInfoBinding
    private val model: MainViewModel by activityViewModels()

    @Inject
    lateinit var repository: Repository

    @Inject
    lateinit var localDatabase: LocalDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentStationInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.itemTransaction.root.isVisible = model.selectedTransaction != null
        model.selectedTransaction?.let {
            binding.itemTransaction.fillWithData(it)
        }

        binding.title.text = model.selectedStation.name
        if (model.selectedStation.group?.main?.id != null) {
            val url = repository.getStationGroupImage(model.selectedStation.group!!.main!!.id)
            Glide.with(binding.logo)
                .load(url)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .into(binding.logo)
        } else {
            binding.logo.setImageResource(R.drawable.default_station)
        }
        binding.address.text = model.selectedStation.address.address

        val primaryColor = requireContext().resolveColorAttr(android.R.attr.textColorPrimary)
        val secondaryColor = requireContext().resolveColorAttr(android.R.attr.textColorSecondary)

        val text1 = SpannableStringBuilder()
            .color(secondaryColor) { append("Топливо:") }
        val text2 = SpannableStringBuilder()
            .color(secondaryColor) { append("Стоимость:") }

        for (service in model.selectedStation.services ?: emptyList()) {
            val name = service.shortname ?: service.name
            val price = (service.price.max().toDouble() / 100).format(2)
            text1
                .color(secondaryColor) { append("\n$name") }
            text2
                .color(primaryColor) { bold { append("\n$price ₽") } }
        }

        if (model.selectedStation.services?.isNotEmpty() == true) {
            binding.text1.text = text1
            binding.text2.text = text2
        }

        binding.goBtn.isVisible =
            model.selectedStation.state.id == 0 && model.selectedStation.address.latitude != null && model.selectedStation.address.longitude != null
        binding.goBtn.setOnClickListener {
            findNavController().popBackStack()
            findNavController().navigate(R.id.station_select_fragment)
        }

        val favour = localDatabase.getFavour().toMutableList()
        binding.icFavour.setImageResource(if (model.selectedStation.id in favour) R.drawable.ic_star_solid else R.drawable.ic_star_stroke)
        binding.icFavour.setOnClickListener {
            if (model.selectedStation.id in favour) {
                favour.remove(model.selectedStation.id)
            } else {
                favour.add(model.selectedStation.id)
            }
            localDatabase.setFavour(favour)
            binding.icFavour.setImageResource(if (model.selectedStation.id in favour) R.drawable.ic_star_solid else R.drawable.ic_star_stroke)
        }

        binding.code.text = model.selectedStation.number.toString()
    }

    @ColorInt
    fun Context.resolveColorAttr(@AttrRes colorAttr: Int): Int {
        val resolvedAttr = resolveThemeAttr(colorAttr)
        val colorRes =
            if (resolvedAttr.resourceId != 0) resolvedAttr.resourceId else resolvedAttr.data
        return ContextCompat.getColor(this, colorRes)
    }

    private fun Context.resolveThemeAttr(@AttrRes attrRes: Int): TypedValue {
        val typedValue = TypedValue()
        theme.resolveAttribute(attrRes, typedValue, true)
        return typedValue
    }
}