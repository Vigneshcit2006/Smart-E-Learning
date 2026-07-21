package com.l2m.elearning.ui.fragments.course

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.l2m.elearning.R
import com.l2m.elearning.data.model.Course
import com.l2m.elearning.data.model.Lesson
import com.l2m.elearning.databinding.FragmentCourseDetailsBinding
import com.l2m.elearning.ui.activities.PlayerActivity
import com.l2m.elearning.ui.adapter.LessonAdapter
import com.l2m.elearning.ui.adapter.ReviewAdapter
import com.l2m.elearning.ui.viewmodel.CourseDetailsUiState
import com.l2m.elearning.ui.viewmodel.CourseDetailsViewModel
import com.l2m.elearning.utils.formatCourseDuration
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class CourseDetailsFragment : Fragment() {

    private var _binding: FragmentCourseDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CourseDetailsViewModel by viewModels()
    private val args: CourseDetailsFragmentArgs by navArgs()

    private lateinit var lessonAdapter: LessonAdapter
    private lateinit var reviewAdapter: ReviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCourseDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()

        viewModel.load(args.courseId)
    }

    private fun setupRecyclerViews() {
        lessonAdapter = LessonAdapter { lesson -> onLessonClicked(lesson) }
        binding.recyclerLessons.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerLessons.adapter = lessonAdapter

        reviewAdapter = ReviewAdapter()
        binding.recyclerReviews.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerReviews.adapter = reviewAdapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
        binding.btnBookmark.setOnClickListener { viewModel.toggleBookmark() }
        binding.btnShare.setOnClickListener { shareCourse() }
        binding.btnRetry.setOnClickListener { viewModel.load(args.courseId) }
        binding.btnAddReview.setOnClickListener { showAddReviewDialog() }
        binding.btnEnroll.setOnClickListener {
            val state = viewModel.state.value
            if (state?.isEnrolled != true) {
                viewModel.enroll()
            }
        }
    }

    private fun onLessonClicked(lesson: Lesson) {
        val state = viewModel.state.value ?: return
        val uiState = state.lessons.find { it.lesson.id == lesson.id }
        if (uiState?.isLocked == true) {
            Snackbar.make(binding.root, R.string.enroll_to_unlock_lesson, Snackbar.LENGTH_SHORT).show()
        } else {
            startActivity(PlayerActivity.newIntent(requireContext(), args.courseId, lesson.id))
        }
    }

    private fun shareCourse() {
        val course = viewModel.state.value?.course ?: return
        val shareText = getString(R.string.share_course_text, course.title)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, course.title))
    }

    private fun showAddReviewDialog() {
        val context = requireContext()

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (24 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, 0)
        }

        val ratingLabel = TextView(context).apply {
            text = getString(R.string.your_rating)
            textSize = 13f
        }
        container.addView(ratingLabel)

        val ratingBar = RatingBar(context).apply {
            numStars = 5
            stepSize = 1f
            rating = 5f
        }
        container.addView(
            ratingBar,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = (8 * resources.displayMetrics.density).toInt()
            }
        )

        val commentInput = EditText(context).apply {
            hint = getString(R.string.write_your_review)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            minLines = 3
            maxLines = 5
        }
        container.addView(
            commentInput,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = (16 * resources.displayMetrics.density).toInt()
            }
        )

        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.add_review)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.submit) { _, _ ->
                val reviewerName = FirebaseAuth.getInstance().currentUser?.displayName ?: "Student"
                viewModel.submitReview(
                    rating = ratingBar.rating,
                    comment = commentInput.text?.toString().orEmpty(),
                    reviewerName = reviewerName
                )
            }
            .show()
    }

    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state -> renderState(state) }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                viewModel.consumeError()
            }
        }
    }

    private fun renderState(state: CourseDetailsUiState) {
        binding.progressLoading.isVisible = state.isLoading
        binding.layoutError.isVisible = !state.isLoading && state.error != null && state.course == null
        binding.scrollContent.isVisible = state.course != null

        if (state.error != null && state.course == null) {
            binding.textError.text = state.error
        }

        val course = state.course ?: return
        bindCourse(course)
        bindEnrollment(state)
        bindLessons(state)
        bindReviews(state)
    }

    private fun bindCourse(course: Course) {
        binding.textCourseTitle.text = course.title
        binding.textInstructorName.text = course.instructorName
        binding.textDescription.text = course.description
        binding.textLevel.text = course.level.uppercase(Locale.getDefault())
        binding.textDuration.text = course.durationMinutes.formatCourseDuration()
        binding.textLessonCount.text = getString(R.string.lessons_count_format, course.totalLessons)
        binding.textRating.text = String.format(Locale.getDefault(), "%.1f (%d)", course.rating, course.ratingCount)

        Glide.with(binding.imageHeader)
            .load(course.thumbnailUrl)
            .placeholder(R.drawable.bg_gradient_primary)
            .error(R.drawable.bg_gradient_primary)
            .into(binding.imageHeader)

        Glide.with(binding.imageInstructor)
            .load(course.instructorImageUrl)
            .placeholder(R.drawable.ic_person)
            .error(R.drawable.ic_person)
            .into(binding.imageInstructor)
    }

    private fun bindEnrollment(state: CourseDetailsUiState) {
        binding.btnBookmark.setImageResource(
            if (state.isBookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
        )

        if (state.isEnrolled) {
            binding.btnEnroll.text = getString(R.string.continue_course)
            binding.layoutProgress.isVisible = true
            binding.progressCourse.progress = state.progressPercentage
            binding.textProgressPercentage.text = getString(
                R.string.progress_percentage_format,
                state.progressPercentage
            )
            binding.btnEnroll.setOnClickListener {
                val firstIncomplete = state.lessons.firstOrNull { !it.isCompleted }?.lesson
                    ?: state.lessons.firstOrNull()?.lesson
                if (firstIncomplete != null) {
                    startActivity(PlayerActivity.newIntent(requireContext(), args.courseId, firstIncomplete.id))
                } else {
                    Snackbar.make(binding.root, "No lessons are available for this course yet", Snackbar.LENGTH_SHORT).show()
                }
            }
        } else {
            binding.btnEnroll.text = getString(R.string.enroll_now)
            binding.layoutProgress.isVisible = false
            binding.btnEnroll.setOnClickListener { viewModel.enroll() }
        }
    }

    private fun bindLessons(state: CourseDetailsUiState) {
        binding.textLessonsHeader.text = getString(R.string.lessons_header_format, state.lessons.size)
        lessonAdapter.submitList(state.lessons)
    }

    private fun bindReviews(state: CourseDetailsUiState) {
        val course = state.course
        binding.textReviewsSummary.text = if (course != null) {
            String.format(Locale.getDefault(), "%.1f · %d reviews", course.rating, course.ratingCount)
        } else {
            ""
        }
        binding.textNoReviews.isVisible = state.reviews.isEmpty()
        binding.recyclerReviews.isVisible = state.reviews.isNotEmpty()
        reviewAdapter.submitList(state.reviews)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
