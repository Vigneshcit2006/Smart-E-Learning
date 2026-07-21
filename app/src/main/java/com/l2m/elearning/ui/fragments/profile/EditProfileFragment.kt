package com.l2m.elearning.ui.fragments.profile

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.l2m.elearning.R
import com.l2m.elearning.databinding.FragmentEditProfileBinding
import com.l2m.elearning.ui.viewmodel.EditProfileViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels()

    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            Glide.with(this)
                .load(uri)
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(binding.imageAvatar)
            viewModel.updateImage(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
        viewModel.loadProfile()
    }

    private fun setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        binding.btnChangePhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
        binding.imageAvatar.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
        binding.btnSave.setOnClickListener {
            val name = binding.editName.text?.toString().orEmpty()
            val phone = binding.editPhone.text?.toString().orEmpty()
            val institution = binding.editInstitution.text?.toString().orEmpty()
            viewModel.save(name, phone, institution)
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressSave.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !loading
        }
        viewModel.imageUploading.observe(viewLifecycleOwner) { uploading ->
            binding.progressImage.visibility = if (uploading) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                viewModel.consumeError()
            }
        }
        viewModel.user.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.editName.setText(user.name)
                binding.editEmail.setText(user.email)
                binding.editPhone.setText(user.phone)
                binding.editInstitution.setText(user.institution)
                if (selectedImageUri == null) {
                    Glide.with(this)
                        .load(user.profileImageUrl)
                        .placeholder(R.drawable.ic_person)
                        .error(R.drawable.ic_person)
                        .into(binding.imageAvatar)
                }
            }
        }
        viewModel.saveSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                viewModel.consumeSaveSuccess()
                Snackbar.make(binding.root, R.string.profile_updated_successfully, Snackbar.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
