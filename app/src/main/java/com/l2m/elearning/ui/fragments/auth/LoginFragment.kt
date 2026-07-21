package com.l2m.elearning.ui.fragments.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.l2m.elearning.R
import com.l2m.elearning.data.local.datastore.PreferencesManager
import com.l2m.elearning.databinding.FragmentLoginBinding
import com.l2m.elearning.ui.activities.AuthActivity
import com.l2m.elearning.ui.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    @Inject lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefillRememberedEmail()
        setupClickListeners()
        observeViewModel()
    }

    private fun prefillRememberedEmail() {
        viewLifecycleOwner.lifecycleScope.launch {
            val remembered = preferencesManager.rememberMe.first()
            if (remembered) {
                binding.checkboxRememberMe.isChecked = true
                binding.editEmail.setText(preferencesManager.lastEmail.first())
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.editEmail.text?.toString().orEmpty().trim()
            val password = binding.editPassword.text?.toString().orEmpty()
            viewModel.login(email, password, binding.checkboxRememberMe.isChecked)
        }
        binding.textForgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_forgotPassword)
        }
        binding.textRegisterLink.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressLogin.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !loading
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                viewModel.consumeError()
            }
        }
        viewModel.loginSuccess.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                if (!user.isEmailVerified) {
                    Snackbar.make(binding.root, "Tip: verify your email from your profile settings", Snackbar.LENGTH_SHORT).show()
                }
                viewModel.consumeLoginSuccess()
                (requireActivity() as AuthActivity).navigateToMain()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
