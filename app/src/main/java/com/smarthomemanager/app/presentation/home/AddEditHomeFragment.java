package com.smarthomemanager.app.presentation.home;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentAddEditHomeBinding;
import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.model.HomeType;
import com.smarthomemanager.app.domain.model.OwnershipType;
import com.smarthomemanager.app.domain.model.SyncStatus;

import java.util.UUID;

public class AddEditHomeFragment extends Fragment {

    private FragmentAddEditHomeBinding binding;
    private HomeViewModel viewModel;
    private String editingHomeId;
    private Home existingHome;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null && binding != null) {
                    selectedImageUri = uri;
                    Glide.with(this).load(uri).centerCrop().into(binding.ivHomeCover);
                }
            });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentAddEditHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        setupSpinners();

        if (getArguments() != null) {
            editingHomeId = getArguments().getString("homeId");
        }
        if (editingHomeId != null) {
            viewModel.observeHome(editingHomeId).observe(getViewLifecycleOwner(), home -> {
                if (home != null && existingHome == null) {
                    existingHome = home;
                    populateForm(home);
                }
            });
        }

        binding.btnPickHomeImage.setOnClickListener(v -> imagePicker.launch("image/*"));
        binding.btnSaveHome.setOnClickListener(v -> submitHome());

        viewModel.getSaveHomeState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || binding == null) return;
            boolean loading = resource.isLoading();
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSaveHome.setEnabled(!loading);

            if (resource.isSuccess()) {
                Navigation.findNavController(requireView()).navigateUp();
            } else if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setupSpinners() {
        String[] typeLabels = new String[HomeType.values().length];
        for (int i = 0; i < HomeType.values().length; i++) {
            typeLabels[i] = HomeType.values()[i].getLabel();
        }
        binding.spinnerHomeType.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, typeLabels));

        String[] ownerLabels = new String[OwnershipType.values().length];
        for (int i = 0; i < OwnershipType.values().length; i++) {
            ownerLabels[i] = OwnershipType.values()[i].getLabel();
        }
        binding.spinnerOwnershipType.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, ownerLabels));
    }

    private void populateForm(Home h) {
        binding.etHomeName.setText(h.getHomeName());
        binding.spinnerHomeType.setSelection(h.getHomeType().ordinal());
        binding.spinnerOwnershipType.setSelection(h.getOwnershipType().ordinal());
        binding.etAddress.setText(h.getAddress());
        binding.etCity.setText(h.getCity());
        binding.etState.setText(h.getState());
        binding.etPinCode.setText(h.getPinCode());
        binding.etCountry.setText(h.getCountry());
        binding.etFloorsCount.setText(String.valueOf(h.getFloorsCount()));
        binding.etRoomsCount.setText(String.valueOf(h.getRoomsCount()));
        if (h.getConstructionYear() != null) {
            binding.etConstructionYear.setText(String.valueOf(h.getConstructionYear()));
        }
        if (h.getCarpetArea() != null) {
            binding.etCarpetArea.setText(String.valueOf(h.getCarpetArea()));
        }
        binding.etElectricityInfo.setText(h.getElectricityInfo());
        if (h.getImageUrl() != null && !h.getImageUrl().isEmpty()) {
            Glide.with(this).load(h.getImageUrl()).centerCrop().into(binding.ivHomeCover);
        }
    }

    private void submitHome() {
        String id = existingHome != null ? existingHome.getHomeId() : UUID.randomUUID().toString();
        String ownerId = existingHome != null ? existingHome.getOwnerId() : viewModel.getCurrentUserId();
        HomeType homeType = HomeType.values()[binding.spinnerHomeType.getSelectedItemPosition()];
        OwnershipType ownershipType = OwnershipType.values()[binding.spinnerOwnershipType.getSelectedItemPosition()];

        int floors = parseInt(textOf(binding.etFloorsCount), 1);
        int rooms = parseInt(textOf(binding.etRoomsCount), 1);
        Integer year = parseNullableInt(textOf(binding.etConstructionYear));
        Double area = parseNullableDouble(textOf(binding.etCarpetArea));
        long now = System.currentTimeMillis();

        Home home = new Home(
                id,
                ownerId,
                textOf(binding.etHomeName),
                homeType,
                textOf(binding.etAddress),
                textOf(binding.etCity),
                textOf(binding.etState),
                textOf(binding.etPinCode),
                textOf(binding.etCountry).isEmpty() ? "India" : textOf(binding.etCountry),
                floors,
                rooms,
                year,
                area,
                existingHome != null ? existingHome.getImageUrl() : "",
                ownershipType,
                textOf(binding.etElectricityInfo),
                existingHome != null ? existingHome.getStatus() : "ACTIVE",
                existingHome != null ? existingHome.getCreatedAt() : now,
                now,
                SyncStatus.PENDING_SYNC
        );

        if (existingHome == null) {
            viewModel.createHome(home, selectedImageUri);
        } else {
            viewModel.updateHome(home);
        }
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private int parseInt(String val, int fallback) {
        try { return Integer.parseInt(val); } catch (NumberFormatException e) { return fallback; }
    }

    private Integer parseNullableInt(String val) {
        if (val.isEmpty()) return null;
        try { return Integer.parseInt(val); } catch (NumberFormatException e) { return -1; }
    }

    private Double parseNullableDouble(String val) {
        if (val.isEmpty()) return null;
        try { return Double.parseDouble(val); } catch (NumberFormatException e) { return -1.0; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
