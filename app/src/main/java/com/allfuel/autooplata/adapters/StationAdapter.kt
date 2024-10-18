package com.allfuel.autooplata.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.ItemStationBinding
import com.allfuel.autooplata.model.valueobjects.StationGroup
import com.allfuel.autooplata.repository.Repository
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import jp.wasabeef.glide.transformations.GrayscaleTransformation

class StationAdapter(private val stations: List<StationGroup>, private val repository: Repository) :
    RecyclerView.Adapter<StationAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemStationBinding) : RecyclerView.ViewHolder(binding.root)

    private val filteredGroups = stations.groupBy { it.main!!.id }.map { it.value.first() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemStationBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stationGroup = filteredGroups[position]
        with(holder.binding) {
            checkbox.setImageResource(if (stationGroup.isChecked) R.drawable.ic_box_checked else R.drawable.ic_box_unchecked)
            Glide.with(station)
                .load(repository.getStationGroupImage(stationGroup.main!!.id))
                .let {
                    if (!stationGroup.isChecked) {
                        return@let it.apply(RequestOptions.bitmapTransform(GrayscaleTransformation()))
                    }
                    return@let it
                }
                .into(station)

            root.setOnClickListener {
                val checked = !stationGroup.isChecked
                stations.forEach {
                    if (it.main!!.id == stationGroup.main.id) {
                        it.isChecked = checked
                    }
                }
                checkbox.setImageResource(if (stationGroup.isChecked) R.drawable.ic_box_checked else R.drawable.ic_box_unchecked)
                Glide.with(station)
                    .load(repository.getStationGroupImage(stationGroup.main.id))
                    .let {
                        if (!stationGroup.isChecked) {
                            return@let it.apply(RequestOptions.bitmapTransform(GrayscaleTransformation()))
                        }
                        return@let it
                    }
                    .into(station)
            }
        }
    }

    override fun getItemCount() = filteredGroups.size
}