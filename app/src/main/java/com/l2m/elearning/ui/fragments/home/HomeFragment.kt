package com.l2m.elearning.ui.fragments.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.l2m.elearning.R
import com.l2m.elearning.databinding.FragmentHomeBinding
import com.l2m.elearning.ui.adapter.CategoryAdapter
import com.l2m.elearning.ui.adapter.CourseAdapter
import com.l2m.elearning.ui.viewmodel.HomeUiState
import com.l2m.elearning.ui.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var continueLearningAdapter: CourseAdapter
    private lateinit var featuredAdapter: CourseAdapter
    private lateinit var popularAdapter: CourseAdapter
    private lateinit var recentlyAddedAdapter: CourseAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapters()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupAdapters() {
        categoryAdapter = CategoryAdapter { category ->
            findNavController().navigate(
                HomeFragmentDirections.actionHomeToCourseList(category.id, category.name)
            )
        }
        binding.recyclerCategories.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = categoryAdapter
        }

        continueLearningAdapter = buildCourseAdapter()
        binding.recyclerContinueLearning.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = continueLearningAdapter
        }

        featuredAdapter = buildCourseAdapter()
        binding.recyclerFeatured.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = featuredAdapter
        }

        popularAdapter = buildCourseAdapter()
        binding.recyclerPopular.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = popularAdapter
        }

        recentlyAddedAdapter = buildCourseAdapter()
        binding.recyclerRecentlyAdded.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = recentlyAddedAdapter
        }
    }

    private fun buildCourseAdapter(): CourseAdapter = CourseAdapter(
        onClick = { course ->
            findNavController().navigate(
                HomeFragmentDirections.actionHomeToCourseDetails(course.id)
            )
        },
        onBookmarkClick = { course -> viewModel.toggleBookmark(course) }
    )

    private fun setupClickListeners() {
        binding.layoutSearchBar.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)
        }
        binding.swipeRefreshHome.setOnRefreshListener {
            viewModel.loadHome()
        }
    }

    private fun observeViewModel() {
        viewModel.homeState.observe(viewLifecycleOwner) { state ->
            renderState(state)
        }
    }

    private fun renderState(state: HomeUiState) {
        binding.swipeRefreshHome.isRefreshing = state.isLoading

        categoryAdapter.submitList(state.categories)
        featuredAdapter.submitList(state.featured)
        popularAdapter.submitList(state.popular)
        recentlyAddedAdapter.submitList(state.recentlyAdded)
        continueLearningAdapter.submitList(state.continueLearning)

        binding.layoutContinueLearning.visibility =
            if (state.continueLearning.isEmpty()) View.GONE else View.VISIBLE

        if (!state.error.isNullOrBlank()) {
            Snackbar.make(binding.root, state.error, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
