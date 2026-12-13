package com.smarthomemanager.app.presentation.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentHomeDetailBinding;
import com.smarthomemanager.app.domain.model.Home;

public class HomeDetailFragment extends Fragment {

    private FragmentHomeDetailBinding binding;
    private HomeViewModel viewModel;
    private String homeId;
    private Home currentHome;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        homeId = getArguments() != null ? getArguments().getString("homeId") : null;
        if (homeId == null) {
            Navigation.findNavController(view).navigateUp();
            return;
        }

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        viewModel.observeHome(homeId).observe(getViewLifecycleOwner(), home -> {
            if (home == null || binding == null) return;
            currentHome = home;
            renderHome(home);
        });

        viewModel.getActionState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || binding == null) return;
            if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });

        setupListeners();
    }

    private void renderHome(Home h) {
        binding.tvHomeName.setText(h.getHomeName());
        binding.tvHomeType.setText(h.getHomeType().getLabel() + " • " + h.getOwnershipType().getLabel());
        binding.tvHomeAddress.setText(h.getAddress() + "\n" + h.getFormattedLocation() + ", " + h.getCountry());
        binding.tvHomeSpecs.setText(getString(R.string.home_stats_format, h.getFloorsCount(), h.getRoomsCount()));

        if (h.getImageUrl() != null && !h.getImageUrl().isEmpty()) {
            Glide.with(this).load(h.getImageUrl()).centerCrop().into(binding.ivHomeHeader);
        }

        boolean isOwner = h.getOwnerId().equals(viewModel.getCurrentUserId());
        binding.layoutOwnerActions.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        binding.btnArchiveHome.setText(h.isArchived() ? R.string.action_restore_home : R.string.action_archive_home);
    }

    private void setupListeners() {
        binding.cardFloorsRooms.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("homeId", homeId);
            args.putBoolean("isOwner", currentHome != null && currentHome.getOwnerId().equals(viewModel.getCurrentUserId()));
            Navigation.findNavController(v).navigate(R.id.action_home_detail_to_floors_rooms, args);
        });

        binding.cardFamilyMembers.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("homeId", homeId);
            args.putString("homeName", currentHome != null ? currentHome.getHomeName() : "");
            args.putBoolean("isOwner", currentHome != null && currentHome.getOwnerId().equals(viewModel.getCurrentUserId()));
            Navigation.findNavController(v).navigate(R.id.action_home_detail_to_family_members, args);
        });

        binding.cardActivityLogs.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("homeId", homeId);
            Navigation.findNavController(v).navigate(R.id.action_home_detail_to_activity_logs, args);
        });

        binding.btnEditHome.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("homeId", homeId);
            Navigation.findNavController(v).navigate(R.id.action_home_detail_to_add_edit_home, args);
        });

        binding.btnArchiveHome.setOnClickListener(v -> {
            if (currentHome == null) return;
            viewModel.archiveHome(homeId, !currentHome.isArchived());
        });

        binding.btnDeleteHome.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_home_title)
                .setMessage(R.string.delete_home_warning)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete_home, (d, w) -> {
                    viewModel.deleteHome(homeId);
                    Navigation.findNavController(requireView()).navigateUp();
                })
                .show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
