package com.smarthomemanager.app.presentation.profile;

import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentProfileBinding;
import com.smarthomemanager.app.presentation.main.MainActivity;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;
    private Uri selectedPhotoUri;

    private final ActivityResultLauncher<String> photoPicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null && binding != null) {
                    selectedPhotoUri = uri;
                    Glide.with(this)
                            .load(uri)
                            .circleCrop()
                            .placeholder(R.drawable.ic_person)
                            .into(binding.ivAvatar);
                }
            });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(ProfileViewModel.class);

        observeData();
        setupListeners();
    }

    private void observeData() {
        viewModel.observeCurrentUser().observe(getViewLifecycleOwner(), profile -> {
            if (profile == null || binding == null) return;
            binding.etName.setText(profile.getName());
            binding.etEmail.setText(profile.getEmail());
            binding.etPhone.setText(profile.getPhone());
            binding.tvSyncBadge.setText(profile.getSyncStatus().name());

            if (selectedPhotoUri == null && profile.getPhotoUrl() != null && !profile.getPhotoUrl().isEmpty()) {
                Glide.with(this)
                        .load(profile.getPhotoUrl())
                        .circleCrop()
                        .placeholder(R.drawable.ic_person)
                        .into(binding.ivAvatar);
            }
        });

        viewModel.getUpdateState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || binding == null) return;
            binding.progressBar.setVisibility(resource.isLoading() ? View.VISIBLE : View.GONE);
            binding.btnSaveProfile.setEnabled(!resource.isLoading());

            if (resource.isSuccess()) {
                selectedPhotoUri = null;
                Snackbar.make(binding.getRoot(), R.string.profile_updated, Snackbar.LENGTH_SHORT).show();
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getPasswordState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || binding == null) return;
            if (resource.isSuccess()) {
                Snackbar.make(binding.getRoot(), R.string.password_changed_success, Snackbar.LENGTH_SHORT).show();
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getDeleteAccountState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || binding == null) return;
            if (resource.isSuccess()) {
                if (requireActivity() instanceof MainActivity) {
                    ((MainActivity) requireActivity()).navigateToAuth();
                }
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        binding.btnChangePhoto.setOnClickListener(v -> photoPicker.launch("image/*"));

        binding.btnSaveProfile.setOnClickListener(v -> {
            String name = binding.etName.getText() == null ? "" : binding.etName.getText().toString();
            String phone = binding.etPhone.getText() == null ? "" : binding.etPhone.getText().toString();
            viewModel.updateProfile(name, phone, selectedPhotoUri);
        });

        binding.btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        binding.btnDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());
    }

    private void showChangePasswordDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etCurrent = new EditText(requireContext());
        etCurrent.setHint(R.string.hint_current_password);
        etCurrent.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etCurrent);

        EditText etNew = new EditText(requireContext());
        etNew.setHint(R.string.hint_new_password);
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNew);

        EditText etConfirm = new EditText(requireContext());
        etConfirm.setHint(R.string.hint_confirm_password);
        etConfirm.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etConfirm);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_change_password)
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_update, (dialog, which) -> viewModel.changePassword(
                        etCurrent.getText().toString(),
                        etNew.getText().toString(),
                        etConfirm.getText().toString()
                ))
                .show();
    }

    private void showDeleteAccountDialog() {
        EditText etPassword = new EditText(requireContext());
        etPassword.setHint(R.string.hint_current_password_optional_google);
        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_account_title)
                .setMessage(R.string.delete_account_warning)
                .setView(etPassword)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete_account, (dialog, which) ->
                        viewModel.deleteAccount(etPassword.getText().toString()))
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
