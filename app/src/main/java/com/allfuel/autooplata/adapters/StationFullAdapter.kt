package com.allfuel.autooplata.adapters

import android.location.Location
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.databinding.ItemStationFullBinding
import com.allfuel.autooplata.model.valueobjects.Station

class StationFullAdapter(
    private val stations: List<Station>,
    private val location: Location?,
    val onClick: (Station) -> Unit
) :
    RecyclerView.Adapter<StationFullAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemStationFullBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemStationFullBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val station = stations[position]
        with(holder.binding) {
            title.text = station.name
            avgDistance.text = if (location == null) {
                ""
            } else {
                val testLoc = Location("TEST")
                testLoc.latitude = station.address.latitude ?: 0.0
                testLoc.longitude = station.address.longitude ?: 0.0
                val distance = testLoc.distanceTo(location) / 1000
                "~${distance.toInt()} км"
            }
            address.text = station.address.address
            root.setOnClickListener {
                onClick(station)
            }
        }
    }

    override fun getItemCount() = stations.size
}