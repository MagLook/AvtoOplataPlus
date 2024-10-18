package com.allfuel.autooplata.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.ItemNotificationBinding
import com.allfuel.autooplata.model.valueobjects.NotificationData
import java.text.SimpleDateFormat
import java.util.*

class NotificationsAdapter(private val notifications: List<NotificationData>) :
    RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        with(holder.binding) {
            title.text = notification.header + "\n" + notification.body

            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = format.parse(notification.dt)!!
            subtitle.text =
                SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault()).format(date)

            val context = root.context

            if (notification.read == 0) {
                card.setCardBackgroundColor(
                    ContextCompat.getColor(
                        context,
                        R.color.notification_active_card_color
                    )
                )
                title.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.notification_active_title_color
                    )
                )
                subtitle.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.notification_active_subtitle_color
                    )
                )
                indicator.setImageResource(R.drawable.circle_solid)
            } else {
                card.setCardBackgroundColor(
                    ContextCompat.getColor(
                        context,
                        R.color.notification_inactive_card_color
                    )
                )
                title.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.notification_inactive_title_color
                    )
                )
                subtitle.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.notification_inactive_subtitle_color
                    )
                )
                indicator.setImageResource(R.drawable.circle_stroke_primary)
            }
        }
    }

    override fun getItemCount() = notifications.size
}