package com.allfuel.autooplata.fragments

import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.R
import com.allfuel.autooplata.adapters.StationFullAdapter
import com.allfuel.autooplata.databinding.FragmentStationSearchBinding
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.model.response.StationsGetResponse
import com.allfuel.autooplata.model.valueobjects.BottomButtonType
import com.allfuel.autooplata.model.valueobjects.Station
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.hideKeyboard
import com.allfuel.autooplata.utils.onActionDone
import com.allfuel.autooplata.utils.setupBottomNavigation
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StationSearchFragment : Fragment() {
    private val TAG = "StationSearchFragment"
    private lateinit var binding: FragmentStationSearchBinding

    private val model: MainViewModel by activityViewModels()

    @Inject
    lateinit var repository: Repository

    @Inject
    lateinit var localDatabase: LocalDatabase
    private var searchedStations: List<Station> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentStationSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(binding.bottomNavigation, BottomButtonType.MAP)
        binding.queryInput.onActionDone {
            binding.queryInput.hideKeyboard()
        }

        binding.icClose.setOnClickListener {
            binding.queryInput.setText("")
        }

        binding.filterText.text = model.filter.serviceType.value

        var prevQuery: String? = null
        viewLifecycleOwner.lifecycleScope.launch {
            while (true) {
                val query = binding.queryInput.text.toString()
                if (query != prevQuery) {
                    Log.d(TAG, "onViewCreated: $query")
                    val res = repository.searchStations(query, model.filter.getServicesInt())
                    if (res.error == null) {
                        updateAdapter((res as StationsGetResponse).result)
                    }
                    prevQuery = query
                }
                delay(1000L)
            }
        }

        binding.filterMainCard.setOnClickListener {
            findNavController().navigate(R.id.filter_fragment)
        }

        binding.setFilterText.isVisible = model.filter.services.none { it.isChecked }
        binding.selectedFilterText.isVisible = model.filter.services.any { it.isChecked }
        binding.selectedFilterText.text =
            model.filter.services.filter { it.isChecked }
                .joinToString(" ") { it.shortname ?: it.name }
    }

    private fun updateAdapter(stations: List<Station>, favour: Boolean = false) {
        Log.d(TAG, "updateAdapter: $stations")
        searchedStations = stations

        var result = if (favour) {
            val list = localDatabase.getFavour().toSet()
            model.stations.value!!.filter { it.id in list }
        } else {
            stations
        }

        model.lastLocation?.let { location ->
            result = result.sortedBy { station ->
                val testLoc = Location("TEST")
                testLoc.latitude = station.address.latitude ?: 0.0
                testLoc.longitude = station.address.longitude ?: 0.0
                testLoc.distanceTo(location)
            }
        }

        binding.noFoundText.isVisible = result.isEmpty()
        binding.recyclerView.adapter = StationFullAdapter(result, model.lastLocation) {
            model.searchedStations = listOf(it)
            findNavController().popBackStack()
        }
    }
}