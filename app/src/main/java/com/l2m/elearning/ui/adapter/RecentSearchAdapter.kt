package com.l2m.elearning.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.l2m.elearning.data.local.entity.RecentSearchEntity
import com.l2m.elearning.databinding.ItemRecentSearchBinding

class RecentSearchAdapter(
    private val onClick: (String) -> Unit,
    private val onRemoveClick: (String) -> Unit
) : ListAdapter<RecentSearchEntity, RecentSearchAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemRecentSearchBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(entity: RecentSearchEntity) {
            binding.textSearchQuery.text = entity.query
            binding.root.setOnClickListener { onClick(entity.query) }
            binding.imageRemoveSearch.setOnClickListener { onRemoveClick(entity.query) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<RecentSearchEntity>() {
            override fun areItemsTheSame(oldItem: RecentSearchEntity, newItem: RecentSearchEntity) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: RecentSearchEntity, newItem: RecentSearchEntity) = oldItem == newItem
        }
    }
}
