package com.l2m.elearning.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.l2m.elearning.R
import com.l2m.elearning.data.model.Bookmark
import com.l2m.elearning.databinding.ItemBookmarkBinding

class BookmarkAdapter(
    private val onClick: (Bookmark) -> Unit,
    private val onRemoveClick: (Bookmark) -> Unit
) : ListAdapter<Bookmark, BookmarkAdapter.BookmarkViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookmarkViewHolder {
        val binding = ItemBookmarkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookmarkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookmarkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookmarkViewHolder(private val binding: ItemBookmarkBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(bookmark: Bookmark) {
            binding.textBookmarkType.text = bookmark.type.name
            binding.textBookmarkTitle.text = bookmark.title
            Glide.with(binding.imageBookmarkThumbnail)
                .load(bookmark.thumbnailUrl)
                .placeholder(R.drawable.bg_gradient_primary)
                .error(R.drawable.bg_gradient_primary)
                .into(binding.imageBookmarkThumbnail)
            binding.root.setOnClickListener { onClick(bookmark) }
            binding.imageRemoveBookmark.setOnClickListener { onRemoveClick(bookmark) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Bookmark>() {
            override fun areItemsTheSame(oldItem: Bookmark, newItem: Bookmark) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Bookmark, newItem: Bookmark) = oldItem == newItem
        }
    }
}
