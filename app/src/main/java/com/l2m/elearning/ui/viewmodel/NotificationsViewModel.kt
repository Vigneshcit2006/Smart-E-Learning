package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.Notification
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.NotificationRepository
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _notifications = MutableLiveData<List<Notification>>(emptyList())
    val notifications: LiveData<List<Notification>> = _notifications

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        val userId = authRepository.currentUserId
        if (userId.isNullOrBlank()) {
            _notifications.value = emptyList()
            return
        }
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            when (val result = notificationRepository.getForUser(userId)) {
                is Resource.Success -> {
                    _loading.value = false
                    _notifications.value = result.data.sortedByDescending { it.createdAt }
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onNotificationClicked(notification: Notification) {
        if (notification.isRead) return
        viewModelScope.launch {
            notificationRepository.markRead(notification.id)
            _notifications.value = _notifications.value.orEmpty().map { existing ->
                if (existing.id == notification.id) existing.copy(isRead = true) else existing
            }
        }
    }

    fun consumeError() {
        _error.value = null
    }
}
