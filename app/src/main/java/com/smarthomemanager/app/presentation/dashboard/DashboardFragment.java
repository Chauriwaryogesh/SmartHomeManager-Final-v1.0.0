package com.smarthomemanager.app.presentation.dashboard;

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
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentDashboardBinding;
import com.smarthomemanager.app.domain.model.HomeExpense;
import com.smarthomemanager.app.domain.model.HouseholdTask;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(DashboardViewModel.class);

        observeState();
        setupListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.refreshActiveHomeSelection();
    }

    private void observeState() {
        viewModel.observeUserProfile().observe(getViewLifecycleOwner(), profile -> {
            if (binding == null || profile == null) return;
            binding.tvWelcomeTitle.setText(getString(R.string.welcome_user_format, profile.getName()));
            binding.tvUserEmail.setText(profile.getEmail());
        });

        viewModel.observeActiveHome().observe(getViewLifecycleOwner(), home -> {
            if (binding == null) return;
            if (home != null) {
                binding.tvActiveHomeTitle.setText(home.getHomeName());
                binding.tvActiveHomeSubtitle.setText(home.getHomeType().getLabel() + " • " + home.getFormattedLocation());
            } else {
                binding.tvActiveHomeTitle.setText(R.string.no_active_home_title);
                binding.tvActiveHomeSubtitle.setText(R.string.no_active_home_subtitle);
            }
        });

        viewModel.observeActiveHomeAssets().observe(getViewLifecycleOwner(), assets -> {
            if (binding == null) return;
            int count = assets == null ? 0 : assets.size();
            binding.tvKpiAssets.setText("Assets: " + count);
        });

        viewModel.observeActiveHomeTasks().observe(getViewLifecycleOwner(), tasks -> {
            if (binding == null) return;
            int pending = 0;
            if (tasks != null) {
                for (HouseholdTask t : tasks) {
                    if (!"COMPLETED".equalsIgnoreCase(t.getStatus())) pending++;
                }
            }
            binding.tvKpiTasks.setText("Open Tasks: " + pending);
        });

        viewModel.observeActiveHomeExpenses().observe(getViewLifecycleOwner(), expenses -> {
            if (binding == null) return;
            long sum = 0L;
            if (expenses != null) for (HomeExpense e : expenses) sum += e.getAmountPaise();
            binding.tvKpiExpenses.setText("Expenses: " + CurrencyFormatter.formatPaise(sum));
        });

        viewModel.getEmailVerifiedState().observe(getViewLifecycleOwner(), verified -> {
            if (binding == null) return;
            binding.cardEmailVerification.setVisibility(Boolean.TRUE.equals(verified) ? View.GONE : View.VISIBLE);
        });

        viewModel.observeNetworkStatus().observe(getViewLifecycleOwner(), connected -> {
            if (binding == null) return;
            binding.chipConnectivity.setText(Boolean.TRUE.equals(connected) ? R.string.status_online : R.string.status_offline);
        });

        viewModel.observePendingSyncCount().observe(getViewLifecycleOwner(), pendingCount -> {
            if (binding == null) return;
            int count = pendingCount == null ? 0 : pendingCount;
            binding.chipSyncStatus.setText(count == 0
                    ? getString(R.string.sync_status_synced)
                    : getString(R.string.sync_status_pending_format, count));
        });

        viewModel.getVerificationActionState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || binding == null) return;
            if (resource.isSuccess()) {
                Snackbar.make(binding.getRoot(), R.string.verification_email_sent, Snackbar.LENGTH_LONG).show();
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        binding.btnResendVerification.setOnClickListener(v -> viewModel.resendVerificationEmail());
        binding.btnRefreshVerification.setOnClickListener(v -> viewModel.refreshVerificationStatus());
        binding.btnManageProfile.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_dashboard_to_profile));
        binding.btnManageHomes.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.nav_home));
        binding.btnQuickElectricity.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_dashboard_to_electricity));
        binding.btnQuickReports.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_dashboard_to_reports));
        binding.btnQuickNotifications.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_dashboard_to_notifications));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
