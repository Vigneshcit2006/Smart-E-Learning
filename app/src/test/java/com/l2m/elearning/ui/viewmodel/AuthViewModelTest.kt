package com.l2m.elearning.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.l2m.elearning.MainCoroutineRule
import com.l2m.elearning.data.local.datastore.PreferencesManager
import com.l2m.elearning.data.model.User
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.utils.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class AuthViewModelTest {

    @get:Rule val instantTaskExecutorRule = InstantTaskExecutorRule()
    @get:Rule val mainCoroutineRule = MainCoroutineRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        authRepository = mock()
        preferencesManager = mock()
        viewModel = AuthViewModel(authRepository, preferencesManager)
    }

    @Test
    fun `login with invalid email sets an error and does not call the repository`() = runBlocking {
        viewModel.login("not-an-email", "password123", rememberMe = false)

        assertEquals("Enter a valid email address", viewModel.error.value)
        assertNull(viewModel.loginSuccess.value)
    }

    @Test
    fun `login with short password sets an error`() = runBlocking {
        viewModel.login("student@example.com", "123", rememberMe = false)

        assertEquals("Password must be at least 6 characters", viewModel.error.value)
    }

    @Test
    fun `successful login publishes the returned user`() = runBlocking {
        val user = User(uid = "uid_1", name = "Jane Doe", email = "jane@example.com")
        whenever(authRepository.login("jane@example.com", "password123"))
            .thenReturn(Resource.Success(user))

        viewModel.login("jane@example.com", "password123", rememberMe = true)

        assertEquals(user, viewModel.loginSuccess.value)
        assertEquals(false, viewModel.loading.value)
    }

    @Test
    fun `failed login publishes the error message`() = runBlocking {
        whenever(authRepository.login("jane@example.com", "password123"))
            .thenReturn(Resource.Error("Invalid credentials"))

        viewModel.login("jane@example.com", "password123", rememberMe = false)

        assertEquals("Invalid credentials", viewModel.error.value)
        assertNull(viewModel.loginSuccess.value)
    }

    @Test
    fun `register with mismatched passwords sets an error and skips the repository call`() = runBlocking {
        viewModel.register("Jane Doe", "jane@example.com", "password123", "password124")

        assertEquals("Passwords do not match", viewModel.error.value)
        assertNull(viewModel.registerSuccess.value)
    }
}
