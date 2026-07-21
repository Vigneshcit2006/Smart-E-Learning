package com.l2m.elearning.ui.fragments.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.l2m.elearning.databinding.FragmentSearchBinding
import com.l2m.elearning.ui.adapter.CourseAdapter
import com.l2m.elearning.ui.adapter.RecentSearchAdapter
import com.l2m.elearning.ui.viewmodel.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()

    private lateinit var recentSearchAdapter: RecentSearchAdapter
    private lateinit var resultsAdapter: CourseAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        setupSearchInput()
        setupClickListeners()
        observeViewModel()
        focusSearchField()
    }

    private fun setupRecyclerViews() {
        recentSearchAdapter = RecentSearchAdapter(
            onClick = { query ->
                binding.editSearch.setText(query)
                binding.editSearch.setSelection(query.length)
                viewModel.selectRecentSearch(query)
            },
            onRemoveClick = { /* individual removal not supported by repository contract */ }
        )
        binding.recyclerRecentSearches.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recentSearchAdapter
        }

        resultsAdapter = CourseAdapter(
            onClick = { course ->
                findNavController().navigate(
                    SearchFragmentDirections.actionSearchToCourseDetails(course.id)
                )
            }
        )
        binding.recyclerSearchResults.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = resultsAdapter
        }
    }

    private fun setupSearchInput() {
        binding.editSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                viewModel.search(s?.toString().orEmpty())
            }
        })
        binding.editSearch.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.search(textView.text?.toString().orEmpty())
                true
            } else {
                false
            }
        }
    }

    private fun setupClickListeners() {
        binding.textClearHistory.setOnClickListener { viewModel.clearHistory() }
        binding.btnRetry.setOnClickListener {
            viewModel.search(binding.editSearch.text?.toString().orEmpty())
        }
    }

    private fun observeViewModel() {
        viewModel.recentSearches.observe(viewLifecycleOwner) { history ->
            recentSearchAdapter.submitList(history)
            binding.layoutEmptyHistory.visibility =
                if (history.isEmpty() && viewModel.currentQuery.value.isNullOrBlank()) View.VISIBLE else View.GONE
        }

        viewModel.currentQuery.observe(viewLifecycleOwner) { query ->
            updateContentVisibility(query.isNullOrBlank())
        }

        viewModel.results.observe(viewLifecycleOwner) { results ->
            resultsAdapter.submitList(results)
            val query = viewModel.currentQuery.value.orEmpty()
            val hasSearched = viewModel.hasSearched.value == true
            binding.layoutEmptyResults.visibility =
                if (query.isNotBlank() && hasSearched && results.isEmpty() && viewModel.error.value == null) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressSearch.visibility = if (loading) View.VISIBLE else View.GONE
            if (loading) {
                binding.layoutEmptyResults.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            binding.layoutError.visibility = if (!message.isNullOrBlank()) View.VISIBLE else View.GONE
            if (!message.isNullOrBlank()) {
                binding.textErrorMessage.text = message
                binding.recyclerSearchResults.visibility = View.GONE
                binding.layoutEmptyResults.visibility = View.GONE
            }
        }
    }

    private fun updateContentVisibility(queryBlank: Boolean) {
        binding.layoutRecentContainer.visibility = if (queryBlank) View.VISIBLE else View.GONE
        binding.recyclerSearchResults.visibility = if (queryBlank) View.GONE else View.VISIBLE
        if (queryBlank) {
            binding.layoutEmptyResults.visibility = View.GONE
            binding.layoutError.visibility = View.GONE
        } else {
            binding.layoutEmptyHistory.visibility = View.GONE
        }
    }

    private fun focusSearchField() {
        binding.editSearch.requestFocus()
        binding.editSearch.post {
            val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
            imm?.showSoftInput(binding.editSearch, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
