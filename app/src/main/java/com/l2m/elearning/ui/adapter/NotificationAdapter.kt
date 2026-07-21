package com.l2m.elearning.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.l2m.elearning.R
import com.l2m.elearning.data.model.Notification
import com.l2m.elearning.data.model.NotificationType
import com.l2m.elearning.databinding.ItemNotificationBinding
import com.l2m.elearning.utils.formatRelativeTime

class NotificationAdapter(
    private val onClick: (Notification) -> Unit
) : ListAdapter<Notification, NotificationAdapter.NotificationViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NotificationViewHolder(private val binding: ItemNotificationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(notification: Notification) {
            binding.textNotificationTitle.text = notification.title
            binding.textNotificationMessage.text = notification.message
            binding.textNotificationTime.text = notification.createdAt.formatRelativeTime()
            binding.viewUnreadDot.visibility = if (notification.isRead) View.INVISIBLE else View.VISIBLE
            binding.imageNotificationType.setImageResource(
                when (notification.type) {
                    NotificationType.NEW_COURSE -> R.drawable.ic_menu_book
                    NotificationType.ASSIGNMENT_REMINDER -> R.drawable.ic_clock_outline
                    NotificationType.COURSE_UPDATE -> R.drawable.ic_download
                    NotificationType.ANNOUNCEMENT -> R.drawable.ic_notifications_outline
                }
            )
            binding.root.setOnClickListener { onClick(notification) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Notification>() {
            override fun areItemsTheSame(oldItem: Notification, newItem: Notification) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Notification, newItem: Notification) = oldItem == newItem
        }
    }
}
