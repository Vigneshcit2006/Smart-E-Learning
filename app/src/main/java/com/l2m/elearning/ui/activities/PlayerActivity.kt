package com.l2m.elearning.ui.activities

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.l2m.elearning.data.model.Lesson
import com.l2m.elearning.databinding.ActivityPlayerBinding
import com.l2m.elearning.ui.adapter.LessonAdapter
import com.l2m.elearning.ui.viewmodel.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private val viewModel: PlayerViewModel by viewModels()

    private var player: ExoPlayer? = null
    private lateinit var lessonAdapter: LessonAdapter

    private val progressHandler = Handler(Looper.getMainLooper())
    private val progressSaveRunnable = object : Runnable {
        override fun run() {
            player?.let {
                viewModel.saveProgress(it.currentPosition, isCompleted = false)
            }
            progressHandler.postDelayed(this, PROGRESS_SAVE_INTERVAL_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val courseId = intent.getStringExtra(EXTRA_COURSE_ID).orEmpty()
        val lessonId = intent.getStringExtra(EXTRA_LESSON_ID)

        setupLessonList()
        setupControls()
        observeViewModel()

        viewModel.load(courseId, lessonId)
    }

    private fun setupLessonList() {
        lessonAdapter = LessonAdapter { lesson ->
            viewModel.saveProgress(player?.currentPosition ?: 0L, isCompleted = false)
            viewModel.selectLesson(lesson)
        }
        binding.recyclerLessons.adapter = lessonAdapter
    }

    private fun setupControls() {
        binding.btnNextLesson.setOnClickListener {
            markCurrentCompletedIfFinished()
            viewModel.playNext()
        }
        binding.btnPreviousLesson.setOnClickListener {
            viewModel.saveProgress(player?.currentPosition ?: 0L, isCompleted = false)
            viewModel.playPrevious()
        }
    }

    private fun markCurrentCompletedIfFinished() {
        val exo = player ?: return
        val isNearEnd = exo.duration > 0 && exo.currentPosition >= exo.duration - 2000
        viewModel.saveProgress(exo.currentPosition, isCompleted = isNearEnd)
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            lessonAdapter.submitList(state.lessonUiStates)
            binding.progressCourse.progress = state.completionPercentage
            state.currentLesson?.let { lesson ->
                binding.textLessonTitle.text = "${lesson.order}. ${lesson.title}"
                binding.textLessonDescription.text = lesson.description
                val total = state.lessons.size
                binding.textLessonProgress.text =
                    "Lesson ${state.currentIndex + 1} of $total • ${state.completionPercentage}% complete"
                preparePlayback(lesson)
            }
            binding.btnPreviousLesson.isEnabled = state.hasPrevious
            binding.btnNextLesson.isEnabled = true
        }

        viewModel.error.observe(this) { message ->
            message?.let {
                com.google.android.material.snackbar.Snackbar
                    .make(binding.root, it, com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                    .show()
            }
        }
    }

    private var lastPlayedLessonId: String? = null

    private fun preparePlayback(lesson: Lesson) {
        if (lastPlayedLessonId == lesson.id) return
        lastPlayedLessonId = lesson.id

        releasePlayer()
        val exo = ExoPlayer.Builder(this).build()
        player = exo
        binding.playerView.player = exo

        exo.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                binding.progressBuffering.visibility =
                    if (playbackState == Player.STATE_BUFFERING) View.VISIBLE else View.GONE
                if (playbackState == Player.STATE_ENDED) {
                    viewModel.saveProgress(exo.duration.coerceAtLeast(0), isCompleted = true)
                    if (viewModel.state.value?.hasNext == true) viewModel.playNext()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                com.google.android.material.snackbar.Snackbar
                    .make(binding.root, "Playback error: ${error.errorCodeName}", com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                    .show()
            }
        })

        exo.setMediaItem(MediaItem.fromUri(lesson.videoUrl))
        exo.prepare()
        val resumeMs = viewModel.resumePositionMs.value ?: 0L
        if (resumeMs > 0) exo.seekTo(resumeMs)
        exo.playWhenReady = true
    }

    private fun releasePlayer() {
        player?.release()
        player = null
    }

    override fun onResume() {
        super.onResume()
        progressHandler.post(progressSaveRunnable)
    }

    override fun onPause() {
        super.onPause()
        progressHandler.removeCallbacks(progressSaveRunnable)
        player?.let { viewModel.saveProgress(it.currentPosition, isCompleted = false) }
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_COURSE_ID = "extra_course_id"
        private const val EXTRA_LESSON_ID = "extra_lesson_id"
        private const val PROGRESS_SAVE_INTERVAL_MS = 5000L

        fun newIntent(context: Context, courseId: String, lessonId: String? = null): Intent =
            Intent(context, PlayerActivity::class.java).apply {
                putExtra(EXTRA_COURSE_ID, courseId)
                lessonId?.let { putExtra(EXTRA_LESSON_ID, it) }
            }
    }
}
