package com.smarthomemanager.app.presentation.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentForgotPasswordBinding;

public class ForgotPasswordFragment extends Fragment {

    private FragmentForgotPasswordBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentForgotPasswordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        binding.btnSendResetLink.setOnClickListener(v -> {
            String email = binding.etEmail.getText() == null ? "" : binding.etEmail.getText().toString();
            viewModel.resetPassword(email);
        });

        binding.btnBackToLogin.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        viewModel.getResetPasswordState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            boolean loading = resource.isLoading();
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSendResetLink.setEnabled(!loading);

            if (resource.isSuccess()) {
                binding.tvStatusMessage.setVisibility(View.VISIBLE);
                binding.tvStatusMessage.setText(
                        "Password reset instructions have been sent if an account exists for that email.");
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
