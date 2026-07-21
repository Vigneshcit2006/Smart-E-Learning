package com.l2m.elearning.ui.fragments.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.l2m.elearning.R
import com.l2m.elearning.databinding.FragmentRegisterBinding
import com.l2m.elearning.ui.activities.AuthActivity
import com.l2m.elearning.ui.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
        binding.btnRegister.setOnClickListener {
            val name = binding.editName.text?.toString().orEmpty().trim()
            val email = binding.editEmail.text?.toString().orEmpty().trim()
            val password = binding.editPassword.text?.toString().orEmpty()
            val confirm = binding.editConfirmPassword.text?.toString().orEmpty()
            viewModel.register(name, email, password, confirm)
        }
        binding.textLoginLink.setOnClickListener {
            findNavController().navigate(R.id.action_register_to_login)
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressRegister.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnRegister.isEnabled = !loading
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                viewModel.consumeError()
            }
        }
        viewModel.registerSuccess.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                viewModel.consumeRegisterSuccess()
                Snackbar.make(binding.root, R.string.verify_email_message, Snackbar.LENGTH_LONG).show()
                (requireActivity() as AuthActivity).navigateToMain()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
