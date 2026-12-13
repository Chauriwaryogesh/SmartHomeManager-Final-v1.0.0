package com.smarthomemanager.app.presentation.more;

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
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentMoreBinding;
import com.smarthomemanager.app.presentation.main.MainActivity;
import com.smarthomemanager.app.presentation.profile.ProfileViewModel;

public class MoreFragment extends Fragment {

    private FragmentMoreBinding binding;
    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(ProfileViewModel.class);

        binding.cardElectricity.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_electricity));
        binding.cardAppliances.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_appliances));
        binding.cardMaintenance.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_maintenance));
        binding.cardRepairs.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_repairs));
        binding.cardExpenses.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_expenses));
        binding.cardDocuments.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_documents));
        binding.cardReports.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_reports));
        binding.cardNotifications.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_notifications));
        binding.cardProfile.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_profile));
        binding.cardSettings.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_more_to_settings));

        binding.cardPrivacy.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.privacy_terms_title)
                .setMessage(R.string.privacy_terms_summary)
                .setPositiveButton(android.R.string.ok, null)
                .show());

        binding.btnLogout.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_logout, (dialog, which) -> {
                    viewModel.logout();
                    if (requireActivity() instanceof MainActivity) {
                        ((MainActivity) requireActivity()).navigateToAuth();
                    }
                })
                .show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
