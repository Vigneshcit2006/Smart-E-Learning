package com.l2m.elearning.ui.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.l2m.elearning.R
import com.l2m.elearning.data.local.datastore.PreferencesManager
import com.l2m.elearning.databinding.FragmentSettingsBinding
import com.l2m.elearning.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                binding.radioThemeLight.id -> PreferencesManager.THEME_LIGHT
                binding.radioThemeDark.id -> PreferencesManager.THEME_DARK
                else -> PreferencesManager.THEME_SYSTEM
            }
            applyTheme(mode)
            viewModel.setThemeMode(mode)
        }

        binding.rowAbout.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_about)
        }
        binding.rowPrivacyPolicy.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_privacy)
        }
        binding.rowTerms.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_terms)
        }
    }

    private fun applyTheme(mode: String) {
        val nightMode = when (mode) {
            PreferencesManager.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            PreferencesManager.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    private fun observeViewModel() {
        viewModel.themeMode.observe(viewLifecycleOwner) { mode ->
            val radioId = when (mode) {
                PreferencesManager.THEME_LIGHT -> binding.radioThemeLight.id
                PreferencesManager.THEME_DARK -> binding.radioThemeDark.id
                else -> binding.radioThemeSystem.id
            }
            if (binding.radioGroupTheme.checkedRadioButtonId != radioId) {
                binding.radioGroupTheme.check(radioId)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
