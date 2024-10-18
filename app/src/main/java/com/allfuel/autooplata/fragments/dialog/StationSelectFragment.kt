package com.allfuel.autooplata.fragments.dialog

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentSelectStationBinding
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class StationSelectFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentSelectStationBinding
    private val model: MainViewModel by activityViewModels()

    @Inject
    lateinit var repository: Repository

    enum class Navigator {
        YANDEX,
        D_GIS,
        NAVITEL
    }

    private var navigator = Navigator.YANDEX
    private val lat by lazy { model.selectedStation.address.latitude }
    private val long by lazy { model.selectedStation.address.longitude }

    private val GOOGLE_NAVIGATION = "google.navigation:ll=%s,%s"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSelectStationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.stationName.text = model.selectedStation.name

        if (model.selectedStation.group?.main?.id != null) {
            val url = repository.getStationGroupImage(model.selectedStation.group!!.main!!.id)
            Glide.with(binding.stationLogo)
                .load(url)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .into(binding.stationLogo)
        } else {
            binding.stationLogo.setImageResource(R.drawable.default_station)
        }

        updateNavigators()
        binding.yandexBtn.setOnClickListener {
            navigator = Navigator.YANDEX
            updateNavigators()
        }
        binding.dgisBtn.setOnClickListener {
            navigator = Navigator.D_GIS
            updateNavigators()
        }
        binding.navitelBtn.setOnClickListener {
            navigator = Navigator.NAVITEL
            updateNavigators()
        }

        binding.cancelBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.goBtn.setOnClickListener {
            when (navigator) {
                Navigator.YANDEX -> startYandex()
                Navigator.D_GIS -> start2gis()
                Navigator.NAVITEL -> startNavitel()
            }
        }
    }

    private fun startYandex() {
        val uri =
            Uri.parse("yandexnavi://build_route_on_map?lat_to=${lat}&lon_to=${long}")

        var intent = Intent(Intent.ACTION_VIEW, uri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        intent.setPackage("ru.yandex.yandexnavi")

        val packageManager: PackageManager = requireContext().packageManager
        val activities = packageManager.queryIntentActivities(intent, 0)
        val isIntentSafe = activities.size > 0
        if (isIntentSafe) {
            startActivity(intent)
        } else {
            intent = Intent(Intent.ACTION_VIEW).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            intent.data = Uri.parse("market://details?id=ru.yandex.yandexnavi")
            startActivity(intent)
        }
    }

    private fun start2gis() {
        val uri =
            Uri.parse("dgis://2gis.ru/routeSearch/rsType/car/to/${long},${lat}")

        var intent = Intent(Intent.ACTION_VIEW, uri)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        val packageManager: PackageManager = requireContext().packageManager
        val activities = packageManager.queryIntentActivities(intent, 0)
        val isIntentSafe = activities.size > 0
        if (isIntentSafe) {
            startActivity(intent)
        } else {
            intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("market://details?id=ru.dublgis.dgismobile")
            startActivity(intent)
        }
    }

    private fun startNavitel() {
        var intent = Intent(Intent.ACTION_VIEW)
        intent.setPackage("com.navitel")
        intent.data = Uri.parse(String.format(GOOGLE_NAVIGATION, lat, long))
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        val packageManager: PackageManager = requireContext().packageManager
        val activities = packageManager.queryIntentActivities(intent, 0)
        val isIntentSafe = activities.size > 0
        if (isIntentSafe) {
            startActivity(intent)
        } else {
            intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("market://details?id=com.navitel")
            startActivity(intent)
        }
    }

    private fun updateNavigators() {
        binding.yandexRadioBtn.setImageResource(R.drawable.radio_btn_unchecked)
        binding.dgisRadioBtn.setImageResource(R.drawable.radio_btn_unchecked)
        binding.navitelRadioBtn.setImageResource(R.drawable.radio_btn_unchecked)

        when (navigator) {
            Navigator.YANDEX -> binding.yandexRadioBtn.setImageResource(R.drawable.radio_btn_checked)
            Navigator.D_GIS -> binding.dgisRadioBtn.setImageResource(R.drawable.radio_btn_checked)
            Navigator.NAVITEL -> binding.navitelRadioBtn.setImageResource(R.drawable.radio_btn_checked)
        }
    }
}