package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.local.datastore.PreferencesManager
import com.l2m.elearning.data.model.User
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.utils.Resource
import com.l2m.elearning.utils.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loginSuccess = MutableLiveData<User?>()
    val loginSuccess: LiveData<User?> = _loginSuccess

    private val _registerSuccess = MutableLiveData<User?>()
    val registerSuccess: LiveData<User?> = _registerSuccess

    private val _resetEmailSent = MutableLiveData<Boolean?>()
    val resetEmailSent: LiveData<Boolean?> = _resetEmailSent

    fun login(email: String, password: String, rememberMe: Boolean) {
        if (!Validators.isValidEmail(email)) {
            _error.value = "Enter a valid email address"
            return
        }
        if (!Validators.isValidPassword(password)) {
            _error.value = "Password must be at least 6 characters"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> {
                    preferencesManager.setRememberMe(rememberMe, email)
                    _loading.value = false
                    _loginSuccess.value = result.data
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        if (!Validators.isNotBlank(name)) {
            _error.value = "Full name is required"
            return
        }
        if (!Validators.isValidEmail(email)) {
            _error.value = "Enter a valid email address"
            return
        }
        if (!Validators.isValidPassword(password)) {
            _error.value = "Password must be at least 6 characters"
            return
        }
        if (!Validators.passwordsMatch(password, confirmPassword)) {
            _error.value = "Passwords do not match"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            when (val result = authRepository.register(name, email, password)) {
                is Resource.Success -> {
                    _loading.value = false
                    _registerSuccess.value = result.data
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (!Validators.isValidEmail(email)) {
            _error.value = "Enter a valid email address"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            when (val result = authRepository.sendPasswordReset(email)) {
                is Resource.Success -> {
                    _loading.value = false
                    _resetEmailSent.value = true
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun consumeError() { _error.value = null }
    fun consumeLoginSuccess() { _loginSuccess.value = null }
    fun consumeRegisterSuccess() { _registerSuccess.value = null }
}
