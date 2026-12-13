package com.smarthomemanager.app.presentation.operations;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.export.ReportExporter;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentExpensesBinding;
import com.smarthomemanager.app.domain.calculator.ExpenseAggregator;
import com.smarthomemanager.app.domain.model.HomeExpense;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ExpensesFragment extends Fragment {

    private FragmentExpensesBinding binding;
    private OperationsViewModel viewModel;
    private OperationCardAdapter adapter;
    private List<HomeExpense> currentExpenses = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentExpensesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(OperationsViewModel.class);

        adapter = new OperationCardAdapter(new OperationCardAdapter.OnItemActionListener() {
            @Override public void onItemClick(OperationCardItem item) {}
            @Override public void onPrimaryAction(OperationCardItem item) {}
        });
        binding.rvExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvExpenses.setAdapter(adapter);

        binding.fabAddExpense.setOnClickListener(v -> showAddExpenseDialog());
        binding.btnExportExpensesCsv.setOnClickListener(v -> {
            try {
                File f = ReportExporter.exportExpensesCsv(requireContext(), currentExpenses);
                Uri uri = FileProvider.getUriForFile(requireContext(),
                        requireContext().getPackageName() + ".fileprovider", f);
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/csv");
                intent.putExtra(Intent.EXTRA_STREAM, uri);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(intent, getString(R.string.action_share_report)));
            } catch (Exception e) {
                Snackbar.make(binding.getRoot(), "Export failed.", Snackbar.LENGTH_SHORT).show();
            }
        });

        viewModel.observeExpenses().observe(getViewLifecycleOwner(), list -> {
            currentExpenses = list == null ? new ArrayList<>() : list;
            long total = 0L;
            List<OperationCardItem> cards = new ArrayList<>();
            for (HomeExpense e : currentExpenses) {
                total += e.getAmountPaise();
                cards.add(new OperationCardItem(
                        e.getExpenseId(),
                        e.getDescription() + " — " + CurrencyFormatter.formatPaise(e.getAmountPaise()),
                        e.getCategory() + " • " + e.getPaymentMethod(),
                        e.getPaymentStatus(),
                        null
                ));
            }
            binding.tvTotalExpenses.setText("Total Recorded Expenses: " + CurrencyFormatter.formatPaise(total));
            adapter.submitList(cards);
            renderChart();
        });
    }

    private void renderChart() {
        if (binding == null) return;
        Map<String, Long> byCat = ExpenseAggregator.totalsByCategoryPaise(currentExpenses);
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Long> entry : byCat.entrySet()) {
            entries.add(new PieEntry(entry.getValue() / 100f, entry.getKey()));
        }
        if (!entries.isEmpty()) {
            PieDataSet set = new PieDataSet(entries, "Expenses by Category");
            set.setColors(ColorTemplate.MATERIAL_COLORS);
            binding.chartExpenses.setData(new PieData(set));
            binding.chartExpenses.getDescription().setEnabled(false);
            binding.chartExpenses.invalidate();
        }
    }

    private void showAddExpenseDialog() {
        LinearLayout l = new LinearLayout(requireContext());
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        l.setPadding(pad, pad, pad, pad);

        EditText etCat = new EditText(requireContext()); etCat.setHint("Category (Electricity, Grocery, Maintenance...)"); l.addView(etCat);
        EditText etDesc = new EditText(requireContext()); etDesc.setHint("Description"); l.addView(etDesc);
        EditText etAmt = new EditText(requireContext()); etAmt.setHint("Amount (INR)");
        etAmt.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); l.addView(etAmt);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Home Expense")
                .setView(l)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    long now = System.currentTimeMillis();
                    HomeExpense e = new HomeExpense(
                            UUID.randomUUID().toString(), viewModel.getActiveHomeId(),
                            etCat.getText().toString().trim(), etDesc.getText().toString().trim(),
                            CurrencyFormatter.rupeesToPaise(etAmt.getText().toString()), now,
                            "UPI", "", null, null, null, null, "PAID", "", now
                    );
                    viewModel.saveExpense(e);
                }).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
