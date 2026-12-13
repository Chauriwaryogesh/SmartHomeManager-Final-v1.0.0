package com.smarthomemanager.app.presentation.assets;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.export.ReportExporter;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentAssetsBinding;
import com.smarthomemanager.app.domain.model.Asset;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AssetsFragment extends Fragment {

    private FragmentAssetsBinding binding;
    private AssetsViewModel viewModel;
    private AssetAdapter adapter;
    private List<Asset> allAssets = new ArrayList<>();
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentAssetsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(AssetsViewModel.class);

        adapter = new AssetAdapter(asset -> {
            Bundle args = new Bundle();
            args.putString("assetId", asset.getAssetId());
            Navigation.findNavController(requireView()).navigate(R.id.action_assets_to_add_edit_asset, args);
        });
        binding.rvAssets.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAssets.setAdapter(adapter);

        binding.etSearchAssets.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase();
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.btnExportCsv.setOnClickListener(v -> exportCsv());
        binding.btnExportPdf.setOnClickListener(v -> exportPdf());
        binding.fabAddAsset.setOnClickListener(v -> {
            if (viewModel.getActiveHomeId().isEmpty()) {
                Snackbar.make(binding.getRoot(), R.string.select_home_first, Snackbar.LENGTH_LONG).show();
                return;
            }
            Navigation.findNavController(v).navigate(R.id.action_assets_to_add_edit_asset);
        });

        viewModel.observeAssets().observe(getViewLifecycleOwner(), assets -> {
            allAssets = assets == null ? new ArrayList<>() : assets;
            long totalPaise = 0L;
            for (Asset a : allAssets) totalPaise += a.getPurchasePricePaise();
            binding.tvAssetSummary.setText(allAssets.size() + " Assets • Total Value: "
                    + CurrencyFormatter.formatPaise(totalPaise));
            applyFilter();
        });
    }

    private void applyFilter() {
        if (binding == null) return;
        List<Asset> filtered = new ArrayList<>();
        for (Asset a : allAssets) {
            if (searchQuery.isEmpty()
                    || a.getAssetName().toLowerCase().contains(searchQuery)
                    || a.getBrand().toLowerCase().contains(searchQuery)
                    || a.getCategory().getLabel().toLowerCase().contains(searchQuery)
                    || a.getSerialNumber().toLowerCase().contains(searchQuery)) {
                filtered.add(a);
            }
        }
        binding.tvEmptyAssets.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.submitList(filtered);
    }

    private void exportCsv() {
        try {
            File file = ReportExporter.exportAssetsCsv(requireContext(), allAssets);
            shareFile(file, "text/csv");
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "CSV export failed.", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void exportPdf() {
        try {
            List<String> lines = new ArrayList<>();
            for (Asset a : allAssets) {
                lines.add(a.getAssetName() + " | " + a.getCategory().getLabel()
                        + " | " + CurrencyFormatter.formatPaise(a.getPurchasePricePaise())
                        + " | " + a.getStatus().getLabel());
            }
            File file = ReportExporter.exportSummaryPdf(requireContext(), "Home Asset Inventory", lines, "assets_inventory.pdf");
            shareFile(file, "application/pdf");
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "PDF export failed.", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void shareFile(File file, String mimeType) {
        Uri uri = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, getString(R.string.action_share_report)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
