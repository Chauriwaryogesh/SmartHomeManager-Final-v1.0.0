package com.smarthomemanager.app.presentation.assets;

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

import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentAddEditAssetBinding;
import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.model.AssetCategory;
import com.smarthomemanager.app.domain.model.AssetCondition;
import com.smarthomemanager.app.domain.model.AssetStatus;

import java.util.UUID;

public class AddEditAssetFragment extends Fragment {

    private FragmentAddEditAssetBinding binding;
    private AssetsViewModel viewModel;
    private Asset existingAsset;
    private Uri selectedPhotoUri;

    private final ActivityResultLauncher<String> photoPicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) selectedPhotoUri = uri;
            });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentAddEditAssetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(AssetsViewModel.class);

        setupSpinners();
        String assetId = getArguments() != null ? getArguments().getString("assetId") : null;
        if (assetId != null) {
            binding.btnDeleteAsset.setVisibility(View.VISIBLE);
            viewModel.observeAsset(assetId).observe(getViewLifecycleOwner(), asset -> {
                if (asset != null && existingAsset == null) {
                    existingAsset = asset;
                    populate(asset);
                }
            });
        }

        binding.btnPickAssetPhoto.setOnClickListener(v -> photoPicker.launch("image/*"));
        binding.btnSaveAsset.setOnClickListener(v -> submit());
        binding.btnDeleteAsset.setOnClickListener(v -> {
            if (existingAsset != null) {
                viewModel.deleteAsset(existingAsset.getAssetId());
                Navigation.findNavController(v).navigateUp();
            }
        });

        viewModel.getSaveState().observe(getViewLifecycleOwner(), res -> {
            if (res == null || binding == null) return;
            binding.progressBar.setVisibility(res.isLoading() ? View.VISIBLE : View.GONE);
            if (res.isSuccess()) {
                Navigation.findNavController(requireView()).navigateUp();
            } else if (res.isError() && res.getMessage() != null) {
                Snackbar.make(binding.getRoot(), res.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setupSpinners() {
        String[] cats = new String[AssetCategory.values().length];
        for (int i = 0; i < AssetCategory.values().length; i++) cats[i] = AssetCategory.values()[i].getLabel();
        binding.spinnerAssetCategory.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, cats));

        String[] conds = new String[AssetCondition.values().length];
        for (int i = 0; i < AssetCondition.values().length; i++) conds[i] = AssetCondition.values()[i].getLabel();
        binding.spinnerAssetCondition.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, conds));

        String[] statuses = new String[AssetStatus.values().length];
        for (int i = 0; i < AssetStatus.values().length; i++) statuses[i] = AssetStatus.values()[i].getLabel();
        binding.spinnerAssetStatus.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, statuses));
    }

    private void populate(Asset a) {
        binding.etAssetName.setText(a.getAssetName());
        binding.etAssetBrand.setText(a.getBrand());
        binding.etAssetModel.setText(a.getModelNumber());
        binding.etAssetSerial.setText(a.getSerialNumber());
        binding.etAssetPrice.setText(String.valueOf(a.getPurchasePricePaise() / 100.0));
        binding.spinnerAssetCategory.setSelection(a.getCategory().ordinal());
        binding.spinnerAssetCondition.setSelection(a.getCondition().ordinal());
        binding.spinnerAssetStatus.setSelection(a.getStatus().ordinal());
    }

    private void submit() {
        long now = System.currentTimeMillis();
        long pricePaise = CurrencyFormatter.rupeesToPaise(textOf(binding.etAssetPrice));
        Asset asset = new Asset(
                existingAsset != null ? existingAsset.getAssetId() : "AST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                existingAsset != null ? existingAsset.getHomeId() : viewModel.getActiveHomeId(),
                textOf(binding.etAssetName),
                AssetCategory.values()[binding.spinnerAssetCategory.getSelectedItemPosition()],
                textOf(binding.etAssetBrand),
                textOf(binding.etAssetModel),
                textOf(binding.etAssetSerial),
                "",
                existingAsset != null ? existingAsset.getPurchaseDate() : now,
                pricePaise,
                pricePaise,
                existingAsset != null ? existingAsset.getWarrantyStart() : now,
                existingAsset != null ? existingAsset.getWarrantyEnd() : (now + 365L * 24L * 60L * 60L * 1000L),
                "",
                null,
                null,
                AssetCondition.values()[binding.spinnerAssetCondition.getSelectedItemPosition()],
                existingAsset != null ? existingAsset.getImageUrl() : "",
                null,
                null,
                180,
                0L,
                0L,
                "",
                AssetStatus.values()[binding.spinnerAssetStatus.getSelectedItemPosition()],
                viewModel.getCurrentUserId(),
                existingAsset != null ? existingAsset.getCreatedAt() : now,
                now
        );
        viewModel.saveAsset(asset, selectedPhotoUri);
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
