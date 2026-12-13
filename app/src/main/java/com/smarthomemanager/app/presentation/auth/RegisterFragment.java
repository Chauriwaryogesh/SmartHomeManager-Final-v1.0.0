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

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentRegisterBinding;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        binding.btnRegister.setOnClickListener(v -> viewModel.register(
                getText(binding.etFullName),
                getText(binding.etEmail),
                getText(binding.etPassword),
                getText(binding.etConfirmPassword),
                binding.cbAcceptTerms.isChecked()
        ));

        binding.tvViewTerms.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.privacy_terms_title)
                .setMessage(R.string.privacy_terms_summary)
                .setPositiveButton(android.R.string.ok, null)
                .show());

        binding.tvAlreadyHaveAccount.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_register_to_login));

        viewModel.getAuthState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            boolean loading = resource.isLoading();
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnRegister.setEnabled(!loading);

            if (resource.isSuccess() && resource.getData() != null) {
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_register_to_profile_setup);
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private String getText(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
