package com.smarthomemanager.app.presentation.operations;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.export.ReportExporter;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentReportsBinding;
import com.smarthomemanager.app.domain.calculator.ExpenseAggregator;
import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.model.HomeExpense;
import com.smarthomemanager.app.domain.model.HouseholdTask;
import com.smarthomemanager.app.domain.model.MaintenanceRecord;
import com.smarthomemanager.app.domain.model.RepairRecord;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ReportsFragment extends Fragment {

    private FragmentReportsBinding binding;
    private OperationsViewModel viewModel;
    private List<Asset> assets = new ArrayList<>();
    private List<HomeExpense> expenses = new ArrayList<>();
    private List<MaintenanceRecord> maintenances = new ArrayList<>();
    private List<RepairRecord> repairs = new ArrayList<>();
    private List<HouseholdTask> tasks = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(OperationsViewModel.class);

        viewModel.observeAssets().observe(getViewLifecycleOwner(), list -> { assets = list == null ? new ArrayList<>() : list; render(); });
        viewModel.observeExpenses().observe(getViewLifecycleOwner(), list -> { expenses = list == null ? new ArrayList<>() : list; render(); });
        viewModel.observeMaintenance().observe(getViewLifecycleOwner(), list -> { maintenances = list == null ? new ArrayList<>() : list; render(); });
        viewModel.observeRepairs().observe(getViewLifecycleOwner(), list -> { repairs = list == null ? new ArrayList<>() : list; render(); });
        viewModel.observeTasks().observe(getViewLifecycleOwner(), list -> { tasks = list == null ? new ArrayList<>() : list; render(); });

        binding.btnExportFullReportPdf.setOnClickListener(v -> exportPdf());
    }

    private void render() {
        if (binding == null) return;
        long assetVal = 0L;
        int inWarranty = 0;
        long now = System.currentTimeMillis();
        for (Asset a : assets) {
            assetVal += a.getPurchasePricePaise();
            if (a.isWarrantyActive(now)) inWarranty++;
        }
        long dedupSpend = ExpenseAggregator.computeDeduplicatedTotalPaise(expenses, maintenances, repairs);
        int completedTasks = 0;
        for (HouseholdTask t : tasks) {
            if ("COMPLETED".equalsIgnoreCase(t.getStatus())) completedTasks++;
        }
        long repairSpend = 0L;
        for (RepairRecord r : repairs) repairSpend += r.getTotalCostPaise();

        binding.tvReportAssets.setText("Total Assets: " + assets.size()
                + " | Purchase Value: " + CurrencyFormatter.formatPaise(assetVal)
                + " | Active Warranties: " + inWarranty);
        binding.tvReportFinance.setText("Deduplicated Total Household Spend: " + CurrencyFormatter.formatPaise(dedupSpend)
                + " | Repair Expenses: " + CurrencyFormatter.formatPaise(repairSpend));
        binding.tvReportOperations.setText("Maintenance Records: " + maintenances.size()
                + " | Tasks Completed: " + completedTasks + "/" + tasks.size());
    }

    private void exportPdf() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add(binding.tvReportAssets.getText().toString());
            lines.add(binding.tvReportFinance.getText().toString());
            lines.add(binding.tvReportOperations.getText().toString());
            File f = ReportExporter.exportSummaryPdf(requireContext(), "Smart Home Analytics Report", lines, "smart_home_report.pdf");
            Uri uri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", f);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, getString(R.string.action_share_report)));
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "Report export failed.", Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
