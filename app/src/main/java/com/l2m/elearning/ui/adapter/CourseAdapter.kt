package com.l2m.elearning.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.l2m.elearning.R
import com.l2m.elearning.data.model.Course
import com.l2m.elearning.databinding.ItemCourseCardBinding
import java.util.Locale

data class CourseUiState(
    val course: Course,
    val isBookmarked: Boolean = false,
    val progressPercentage: Int? = null // non-null shows a "Continue Learning" progress bar
)

class CourseAdapter(
    private val onClick: (Course) -> Unit,
    private val onBookmarkClick: ((Course) -> Unit)? = null
) : ListAdapter<CourseUiState, CourseAdapter.CourseViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CourseViewHolder(private val binding: ItemCourseCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(state: CourseUiState) {
            val course = state.course
            binding.textCourseTitle.text = course.title
            binding.textCourseInstructor.text = "By ${course.instructorName}"
            binding.textCourseCategory.text = course.categoryName.uppercase(Locale.getDefault())
            binding.textCourseRating.text = String.format(Locale.getDefault(), "%.1f (%d)", course.rating, course.ratingCount)
            binding.textCoursePrice.text = if (course.isFree) "Free" else String.format(Locale.getDefault(), "$%.2f", course.price)

            Glide.with(binding.imageCourseThumbnail)
                .load(course.thumbnailUrl)
                .placeholder(R.drawable.bg_gradient_primary)
                .error(R.drawable.bg_gradient_primary)
                .into(binding.imageCourseThumbnail)

            binding.imageBookmark.setImageResource(
                if (state.isBookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
            )
            binding.imageBookmark.setOnClickListener { onBookmarkClick?.invoke(course) }
            binding.imageBookmark.visibility = if (onBookmarkClick != null) View.VISIBLE else View.GONE

            if (state.progressPercentage != null) {
                binding.progressCourseCompletion.visibility = View.VISIBLE
                binding.progressCourseCompletion.progress = state.progressPercentage
            } else {
                binding.progressCourseCompletion.visibility = View.GONE
            }

            binding.root.setOnClickListener { onClick(course) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CourseUiState>() {
            override fun areItemsTheSame(oldItem: CourseUiState, newItem: CourseUiState) =
                oldItem.course.id == newItem.course.id

            override fun areContentsTheSame(oldItem: CourseUiState, newItem: CourseUiState) =
                oldItem == newItem
        }
    }
}
