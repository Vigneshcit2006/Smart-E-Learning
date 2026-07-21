package com.l2m.elearning.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.User
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.UserRepository
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _imageUploading = MutableLiveData(false)
    val imageUploading: LiveData<Boolean> = _imageUploading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _saveSuccess = MutableLiveData(false)
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _imageUrl = MutableLiveData<String?>()
    val imageUrl: LiveData<String?> = _imageUrl

    fun loadProfile() {
        val uid = authRepository.currentUserId ?: run {
            _error.value = "You are not logged in"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            when (val result = userRepository.getUser(uid)) {
                is Resource.Success -> {
                    _loading.value = false
                    _user.value = result.data
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun save(name: String, phone: String, institution: String) {
        val uid = authRepository.currentUserId ?: run {
            _error.value = "You are not logged in"
            return
        }
        if (name.isBlank()) {
            _error.value = "Name is required"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            when (val result = userRepository.updateProfile(uid, name.trim(), phone.trim(), institution.trim())) {
                is Resource.Success -> {
                    _loading.value = false
                    _saveSuccess.value = true
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun updateImage(uri: Uri) {
        val uid = authRepository.currentUserId ?: run {
            _error.value = "You are not logged in"
            return
        }
        _imageUploading.value = true
        viewModelScope.launch {
            when (val result = userRepository.updateProfileImage(uid, uri)) {
                is Resource.Success -> {
                    _imageUploading.value = false
                    _imageUrl.value = result.data
                }
                is Resource.Error -> {
                    _imageUploading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun consumeError() {
        _error.value = null
    }

    fun consumeSaveSuccess() {
        _saveSuccess.value = false
    }
}
