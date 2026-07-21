package com.l2m.elearning.ui.fragments.notifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.l2m.elearning.data.model.Notification
import com.l2m.elearning.databinding.FragmentNotificationsBinding
import com.l2m.elearning.ui.adapter.NotificationAdapter
import com.l2m.elearning.ui.viewmodel.NotificationsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotificationsViewModel by viewModels()

    private lateinit var adapter: NotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = NotificationAdapter(onClick = ::onNotificationClicked)
        binding.recyclerNotifications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@NotificationsFragment.adapter
        }
    }

    private fun onNotificationClicked(notification: Notification) {
        viewModel.onNotificationClicked(notification)
        if (notification.relatedCourseId.isNotBlank()) {
            findNavController().navigate(
                NotificationsFragmentDirections.actionNotificationsToCourseDetails(notification.relatedCourseId)
            )
        }
    }

    private fun setupClickListeners() {
        binding.btnRetry.setOnClickListener { viewModel.loadNotifications() }
    }

    private fun observeViewModel() {
        viewModel.notifications.observe(viewLifecycleOwner) { notifications ->
            adapter.submitList(notifications)
            binding.layoutEmpty.visibility =
                if (notifications.isEmpty() && viewModel.loading.value != true && viewModel.error.value == null) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressNotifications.visibility = if (loading) View.VISIBLE else View.GONE
            if (loading) {
                binding.layoutEmpty.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            val hasError = !message.isNullOrBlank()
            binding.layoutError.visibility = if (hasError) View.VISIBLE else View.GONE
            if (hasError) {
                binding.textErrorMessage.text = message
                binding.layoutEmpty.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
