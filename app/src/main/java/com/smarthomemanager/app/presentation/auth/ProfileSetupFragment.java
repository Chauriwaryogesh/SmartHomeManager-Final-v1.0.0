package com.smarthomemanager.app.presentation.auth;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentProfileSetupBinding;
import com.smarthomemanager.app.presentation.profile.ProfileViewModel;

public class ProfileSetupFragment extends Fragment {

    private FragmentProfileSetupBinding binding;
    private ProfileViewModel viewModel;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null && binding != null) {
                    selectedImageUri = uri;
                    Glide.with(this)
                            .load(uri)
                            .circleCrop()
                            .placeholder(R.drawable.ic_person)
                            .into(binding.ivProfilePhoto);
                }
            });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentProfileSetupBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(ProfileViewModel.class);

        viewModel.observeCurrentUser().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null && binding != null) {
                if (binding.etName.getText() == null || binding.etName.getText().toString().isEmpty()) {
                    binding.etName.setText(profile.getName());
                }
                if (binding.etPhone.getText() == null || binding.etPhone.getText().toString().isEmpty()) {
                    binding.etPhone.setText(profile.getPhone());
                }
            }
        });

        binding.btnPickPhoto.setOnClickListener(v -> imagePicker.launch("image/*"));

        binding.btnCompleteSetup.setOnClickListener(v -> {
            String name = binding.etName.getText() == null ? "" : binding.etName.getText().toString();
            String phone = binding.etPhone.getText() == null ? "" : binding.etPhone.getText().toString();
            viewModel.updateProfile(name, phone, selectedImageUri);
        });

        binding.btnSkipSetup.setOnClickListener(v -> finishToMain());

        viewModel.getUpdateState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            boolean loading = resource.isLoading();
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnCompleteSetup.setEnabled(!loading);

            if (resource.isSuccess()) {
                finishToMain();
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void finishToMain() {
        if (requireActivity() instanceof AuthActivity) {
            ((AuthActivity) requireActivity()).navigateToMain();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
