package com.l2m.elearning.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.l2m.elearning.R
import com.l2m.elearning.data.model.Lesson
import com.l2m.elearning.databinding.ItemLessonBinding
import com.l2m.elearning.utils.formatDuration

data class LessonUiState(
    val lesson: Lesson,
    val isCompleted: Boolean,
    val isCurrent: Boolean,
    val isLocked: Boolean
)

class LessonAdapter(
    private val onClick: (Lesson) -> Unit
) : ListAdapter<LessonUiState, LessonAdapter.LessonViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LessonViewHolder {
        val binding = ItemLessonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LessonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LessonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LessonViewHolder(private val binding: ItemLessonBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(state: LessonUiState) {
            val lesson = state.lesson
            binding.textLessonTitle.text = "${lesson.order}. ${lesson.title}"
            binding.textLessonDuration.text = lesson.durationSeconds.formatDuration()
            binding.imageLessonStatus.setImageResource(
                when {
                    state.isCompleted -> R.drawable.ic_check_circle
                    state.isCurrent -> R.drawable.ic_pause_circle
                    else -> R.drawable.ic_play_circle
                }
            )
            binding.imageLessonLock.visibility =
                if (state.isLocked) android.view.View.VISIBLE else android.view.View.GONE
            binding.root.alpha = if (state.isLocked) 0.5f else 1f
            binding.root.setOnClickListener { if (!state.isLocked) onClick(lesson) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<LessonUiState>() {
            override fun areItemsTheSame(oldItem: LessonUiState, newItem: LessonUiState) =
                oldItem.lesson.id == newItem.lesson.id

            override fun areContentsTheSame(oldItem: LessonUiState, newItem: LessonUiState) =
                oldItem == newItem
        }
    }
}
