package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.User
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.CertificateRepository
import com.l2m.elearning.domain.repository.UserRepository
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val certificateRepository: CertificateRepository
) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _courseCount = MutableLiveData(0)
    val courseCount: LiveData<Int> = _courseCount

    private val _certificateCount = MutableLiveData(0)
    val certificateCount: LiveData<Int> = _certificateCount

    private val _loggedOut = MutableLiveData(false)
    val loggedOut: LiveData<Boolean> = _loggedOut

    fun loadProfile() {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _error.value = "You are not logged in"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            when (val result = userRepository.getUser(uid)) {
                is Resource.Success -> {
                    _user.value = result.data
                    _courseCount.value = result.data.enrolledCourseIds.size
                    loadCertificateCount(uid)
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    private suspend fun loadCertificateCount(uid: String) {
        when (val result = certificateRepository.getForUser(uid)) {
            is Resource.Success -> {
                _certificateCount.value = result.data.size
                _loading.value = false
            }
            is Resource.Error -> {
                _certificateCount.value = 0
                _loading.value = false
            }
            Resource.Loading -> Unit
        }
    }

    fun logout() {
        authRepository.logout()
        _loggedOut.value = true
    }

    fun consumeError() {
        _error.value = null
    }
}
