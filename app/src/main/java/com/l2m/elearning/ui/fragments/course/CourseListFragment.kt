package com.l2m.elearning.ui.fragments.course

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import com.l2m.elearning.databinding.FragmentCourseListBinding
import com.l2m.elearning.ui.adapter.CourseAdapter
import com.l2m.elearning.ui.viewmodel.CourseListViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourseListFragment : Fragment() {

    private var _binding: FragmentCourseListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CourseListViewModel by viewModels()
    private val args: CourseListFragmentArgs by navArgs()

    private lateinit var courseAdapter: CourseAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCourseListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.textToolbarTitle.text = args.categoryName
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        setupRecyclerView()
        observeViewModel()

        binding.btnRetry.setOnClickListener { viewModel.retry() }

        viewModel.loadCourses(args.categoryId)
    }

    private fun setupRecyclerView() {
        courseAdapter = CourseAdapter(
            onClick = { course ->
                findNavController().navigate(
                    CourseListFragmentDirections.actionCourseListToCourseDetails(course.id)
                )
            },
            onBookmarkClick = { course -> viewModel.toggleBookmark(course) }
        )
        binding.recyclerCourses.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerCourses.adapter = courseAdapter
    }

    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.progressLoading.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            binding.recyclerCourses.visibility =
                if (!state.isLoading && state.error == null && !state.isEmpty) View.VISIBLE else View.GONE
            binding.layoutEmpty.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
            binding.layoutError.visibility = if (state.error != null) View.VISIBLE else View.GONE
            binding.textError.text = state.error

            courseAdapter.submitList(state.courses)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
