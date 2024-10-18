package com.allfuel.autooplata.fragments

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentMapBinding
import com.allfuel.autooplata.databinding.ItemFuelPriceBinding
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.model.valueobjects.Station
import com.allfuel.autooplata.utils.GpsUtils
import com.allfuel.autooplata.utils.format
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.runtime.image.ImageProvider
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapFragment : Fragment() {
    private val TAG = "MapFragment"
    private lateinit var binding: FragmentMapBinding

    private val launcher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            requestPermissions(false)
        }

    private val model: MainViewModel by activityViewModels()

    private val markerTapListener = MapObjectTapListener { p0, p1 ->
        Log.d(TAG, "markerTap: $p0")
        model.selectedStation = p0.userData as Station
        model.selectedTransaction = null
        showStationInfo(p0.userData as Station)
        true
    }

    private var userMarker: PlacemarkMapObject? = null
    private var lastLocation: Location? = null

    private var locationListener: android.location.LocationListener? = null
    private var fusedLocationListener: LocationCallback? = null

    private lateinit var locationManager: LocationManager
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    private var needFocusOnUser = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        locationManager =
            requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        fusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(requireActivity())

        model.onUpdateError.observe(viewLifecycleOwner) {
            Log.d(TAG, "onUpdateError: $it")
            showError()
        }

        binding.okBtn.setOnClickListener {
            model.updateInfo()
            showSplash()
        }

        showSplash()
        if (model.cardsInfoData.value != null) {
            showContent()
            initMap()
        } else {
            model.updateInfo()
            model.cardsInfoData.observe(viewLifecycleOwner) {
                showContent()
                initMap()
            }
        }

        binding.setFilterText.isVisible = model.filter.services.none { it.isChecked }
        binding.selectedFilterText.isVisible = model.filter.services.any { it.isChecked }
        binding.selectedFilterText.text =
            model.filter.services.filter { it.isChecked }
                .joinToString(" ") { it.shortname ?: it.name }
        binding.filterText.text = model.filter.serviceType.value

        binding.filterMainCard.setOnClickListener {
            findNavController().navigate(R.id.filter_fragment)
        }
        binding.searchCard.setOnClickListener {
            findNavController().navigate(R.id.station_search_fragment)
        }

        closeStationInfo()
    }

    private fun showStationInfo(station: Station) {
        binding.stationInfoLayout.isVisible = true
        binding.infoBtnLayout.isVisible = false

        binding.stationNumberText.text = "АЗС №${station.number}"
        binding.closeInfoImage.setOnClickListener {
            closeStationInfo()
        }
        binding.addressText.text = station.address.address
        binding.actionText.text = "Подробнее"
        binding.moreLayout.isVisible = false

        if (lastLocation == null) {
            binding.avgDistance.text = ""
        } else {
            val testLoc = Location("TEST")
            testLoc.latitude = station.address.latitude ?: 0.0
            testLoc.longitude = station.address.longitude ?: 0.0
            val distance = testLoc.distanceTo(lastLocation!!) / 1000
            binding.avgDistance.text = "~${distance.toInt()} км"
        }

        binding.fuelFlow.referencedIds?.forEach { id ->
            val v = binding.moreLayout.findViewById<View>(id)
            binding.moreLayout.removeView(v)
            binding.fuelFlow.removeView(v)
        }

        for (service in model.selectedStation.services ?: emptyList()) {
            val name = service.shortname ?: service.name
            val price = "${(service.price.max().toDouble() / 100).format(2)}₽"
            val productView = ItemFuelPriceBinding.inflate(LayoutInflater.from(requireContext()))
            val serviceNameParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
            productView.fuelName.text = name
            productView.fuelPrice.text = price
            productView.root.layoutParams = serviceNameParams
            productView.root.id = View.generateViewId()

            binding.moreLayout.addView(productView.root)

            val constraintSet = ConstraintSet()
            constraintSet.clone(binding.root)
            constraintSet.connect(
                productView.root.id,
                ConstraintSet.TOP,
                binding.root.id,
                ConstraintSet.TOP,
                0
            )
            constraintSet.connect(
                productView.root.id,
                ConstraintSet.START,
                binding.root.id,
                ConstraintSet.START,
                0
            )
            constraintSet.applyTo(binding.root)

            binding.fuelFlow.addView(productView.root)
        }

        binding.actionText.setOnClickListener {
            binding.moreLayout.isVisible = !binding.moreLayout.isVisible
            binding.actionText.text = if (!binding.moreLayout.isVisible) "Подробнее" else "Скрыть"
        }

        binding.routeBtn.setOnClickListener {
            val uri =
                Uri.parse("yandexnavi://build_route_on_map?lat_to=${station.address.latitude}&lon_to=${station.address.longitude}")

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

        binding.payBtn.setOnClickListener {
            findNavController().navigate(R.id.select_card_fragment)
        }
    }

    private fun closeStationInfo() {
        binding.stationInfoLayout.isVisible = false
        binding.infoBtnLayout.isVisible = true
    }

    private fun showSplash() {
        binding.loadContent.isVisible = true
        binding.content.isVisible = false
        binding.errorContent.isVisible = false
    }

    private fun showContent() {
        binding.loadContent.isVisible = false
        binding.content.isVisible = true
        binding.errorContent.isVisible = false
    }

    private fun showError() {
        binding.loadContent.isVisible = false
        binding.content.isVisible = false
        binding.errorContent.isVisible = true
    }

    private fun initMap() {
        MapKitFactory.initialize(requireContext())
        model.cameraPosition?.let {
            binding.mapView.map.move(
                it
            )
        }

        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.MAP)
        binding.bottomNavigation.mapBtn.setOnClickListener {
            closeStationInfo()
        }

        binding.mapView.map.mapObjects.clear()
        model.updateStations()
        if (model.searchedStations != null) {
            needFocusOnUser = false
            updateStations(model.searchedStations!!)

            model.searchedStations!!.firstOrNull()?.let {
                if (it.address.latitude != null && it.address.longitude != null) {
                    val point = Point(it.address.latitude, it.address.longitude)
                    binding.mapView.map.move(
                        CameraPosition(point, 14f, 0f, 0f),
                        Animation(Animation.Type.SMOOTH, 1f),
                        null
                    )
                }
            }
            model.searchedStations = null
        } else {
            needFocusOnUser = true
            model.stations.observe(viewLifecycleOwner) {
                updateStations(it)
            }
        }
    }

    private fun updateStations(list: List<Station>) {
        userMarker = null
        binding.mapView.map.mapObjects.clear()
        updateUser()
        val iconImage = bitmapFromDrawableRes(requireContext(), R.drawable.station_marker)!!

        val sortedList = if (lastLocation == null) {
            list
        } else {
            list.sortedBy {
                val loc = Location("GPS")
                loc.latitude = it.address.latitude!!
                loc.longitude = it.address.longitude!!
                loc.distanceTo(lastLocation!!)
            }
        }

        for (station in sortedList) {
            addMarker(
                station.address.latitude!!,
                station.address.longitude!!,
                iconImage,
                station
            )
        }
    }

    private fun addMarker(
        latitude: Double,
        longitude: Double,
        bitmap: Bitmap,
        userData: Any? = null
    ): PlacemarkMapObject {
        val marker = binding.mapView.map.mapObjects.addPlacemark(
            Point(latitude, longitude),
            ImageProvider.fromBitmap(bitmap)
        )
        marker.userData = userData
        markerTapListener.let { marker.addTapListener(it) }
        return marker
    }

    override fun onStart() {
        super.onStart()
        requestPermissions()
        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        super.onStop()
        locationListener?.let {
            locationManager.removeUpdates(it)
            locationListener = null
        }
        fusedLocationListener?.let {
            fusedLocationProviderClient.removeLocationUpdates(it)
            fusedLocationListener = null
        }
        userMarker?.let {
            binding.mapView.map.mapObjects.remove(it)
            userMarker = null
        }
        MapKitFactory.getInstance().onStop()
    }

    private fun requestPermissions(force: Boolean = true) {
        if (PERMISSIONS.any {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    it
                ) != PackageManager.PERMISSION_GRANTED
            }) {
            if (force) {
                launcher.launch(PERMISSIONS)
            }
        } else {
            turnGpsOn()
        }
    }

    private fun turnGpsOn() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions()
            return
        }

        GpsUtils(requireActivity()).turnGPSOn()

        locationListener = object : android.location.LocationListener {
            override fun onLocationChanged(location: Location) {
                saveLocation(location)
            }

            override fun onFlushComplete(requestCode: Int) {}
            override fun onProviderDisabled(provider: String) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onLocationChanged(locations: MutableList<Location>) {}
        }
        locationManager.requestLocationUpdates(
            LocationManager.GPS_PROVIDER, 5000, 100f, locationListener!!
        )
        locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let {
            saveLocation(it)
        }
        fusedLocationProviderClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                location?.let {
                    saveLocation(it)
                }
            }

        fusedLocationListener = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)
                saveLocation(p0.locations.maxByOrNull { it.time }!!)
            }
        }

        val locationRequest = LocationRequest.create().apply {
            interval = 5000
            priority = Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        fusedLocationProviderClient.requestLocationUpdates(
            locationRequest,
            fusedLocationListener!!,
            Looper.getMainLooper()
        )
    }

    private fun saveLocation(location: Location) {
        lastLocation = location
        model.lastLocation = location
        updateUser()
    }

    private fun updateUser() {
        try {
            lastLocation?.let { location ->
                val point = Point(location.latitude, location.longitude)
                if (userMarker == null) {
                    userMarker = binding.mapView.map.mapObjects.addPlacemark(
                        point,
                        ImageProvider.fromBitmap(
                            bitmapFromDrawableRes(
                                requireContext(),
                                R.drawable.yandex_icon
                            )!!
                        )
                    )
                    if (needFocusOnUser && model.cameraPosition == null) {
                        binding.mapView.map.move(
                            CameraPosition(point, 14f, 0f, 0f),
                            Animation(Animation.Type.SMOOTH, 1f),
                            null
                        )
                    }
                }
                userMarker!!.geometry = point
            }
        } catch (e: Exception) {
            e.printStackTrace()
            userMarker = null
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        model.cameraPosition = binding.mapView.map.cameraPosition
    }

    private fun bitmapFromDrawableRes(context: Context, @DrawableRes resourceId: Int) =
        convertDrawableToBitmap(AppCompatResources.getDrawable(context, resourceId))

    private fun convertDrawableToBitmap(sourceDrawable: Drawable?): Bitmap? {
        if (sourceDrawable == null) {
            return null
        }
        return if (sourceDrawable is BitmapDrawable) {
            sourceDrawable.bitmap
        } else {
            val constantState = sourceDrawable.constantState ?: return null
            val drawable = constantState.newDrawable().mutate()
            val bitmap: Bitmap = Bitmap.createBitmap(
                drawable.intrinsicWidth, drawable.intrinsicHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        }
    }

    companion object {
        val PERMISSIONS = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ).toTypedArray()
    }
}