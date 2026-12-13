package com.smarthomemanager.app.presentation.electricity;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentElectricityBinding;
import com.smarthomemanager.app.domain.calculator.ElectricityCalculator;
import com.smarthomemanager.app.domain.model.ElectricityBill;
import com.smarthomemanager.app.domain.model.ElectricityMeter;
import com.smarthomemanager.app.domain.model.MeterReading;
import com.smarthomemanager.app.presentation.operations.OperationCardAdapter;
import com.smarthomemanager.app.presentation.operations.OperationCardItem;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ElectricityFragment extends Fragment {

    private FragmentElectricityBinding binding;
    private ElectricityViewModel viewModel;
    private OperationCardAdapter adapter;
    private List<ElectricityMeter> meters = new ArrayList<>();
    private List<MeterReading> readings = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentElectricityBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(ElectricityViewModel.class);

        adapter = new OperationCardAdapter(new OperationCardAdapter.OnItemActionListener() {
            @Override public void onItemClick(OperationCardItem item) {}
            @Override public void onPrimaryAction(OperationCardItem item) {}
        });
        binding.rvElectricityRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvElectricityRecords.setAdapter(adapter);

        binding.btnAddMeter.setOnClickListener(v -> showAddMeterDialog());
        binding.btnAddReading.setOnClickListener(v -> showAddReadingDialog());
        binding.btnAddBill.setOnClickListener(v -> showAddBillDialog());

        viewModel.observeMeters().observe(getViewLifecycleOwner(), list -> {
            meters = list == null ? new ArrayList<>() : list;
            binding.tvMeterCount.setText("Configured Meters: " + meters.size());
        });

        viewModel.observeReadings().observe(getViewLifecycleOwner(), list -> {
            readings = list == null ? new ArrayList<>() : list;
            updateChartAndEstimates();
        });

        viewModel.observeBills().observe(getViewLifecycleOwner(), bills -> {
            List<OperationCardItem> cards = new ArrayList<>();
            if (bills != null) {
                for (ElectricityBill b : bills) {
                    String tag = b.isEstimated() ? "ESTIMATED" : b.getPaymentStatus();
                    cards.add(new OperationCardItem(
                            b.getBillId(),
                            "Bill #" + b.getBillNumber() + " — " + CurrencyFormatter.formatPaise(b.getTotalAmountPaise()),
                            String.format("%.1f kWh consumed", b.getUnitsConsumed()),
                            tag,
                            null
                    ));
                }
            }
            adapter.submitList(cards);
        });

        viewModel.getStatusState().observe(getViewLifecycleOwner(), res -> {
            if (res == null || binding == null) return;
            String msg = res.isError() ? res.getMessage() : res.getData();
            if (msg != null) Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
        });
    }

    private void updateChartAndEstimates() {
        if (binding == null) return;
        List<BarEntry> entries = new ArrayList<>();
        double totalUnits = 0.0;
        for (int i = 0; i < readings.size(); i++) {
            double u = readings.get(i).getUnitsConsumed();
            totalUnits += u;
            entries.add(new BarEntry(i + 1, (float) u));
        }
        if (!entries.isEmpty()) {
            BarDataSet dataSet = new BarDataSet(entries, "Units Consumed (kWh)");
            binding.chartElectricity.setData(new BarData(dataSet));
            binding.chartElectricity.getDescription().setEnabled(false);
            binding.chartElectricity.invalidate();

            double avg = totalUnits / readings.size();
            long estPaise = ElectricityCalculator.calculateEstimatedBillPaise(
                    avg, ElectricityCalculator.defaultConfigurableSlabs(), 12500L, 16.0, 0L);
            binding.tvEstimatedBill.setText("Estimated Next Bill (Slab Tariff): "
                    + CurrencyFormatter.formatPaise(estPaise)
                    + String.format(" (Avg %.1f kWh)", avg));
        } else {
            binding.tvEstimatedBill.setText(R.string.electricity_no_readings_yet);
        }
    }

    private void showAddMeterDialog() {
        LinearLayout layout = makeDialogLayout();
        EditText etProvider = makeEdit(layout, "Provider (e.g. MSEDCL / Tata Power)", InputType.TYPE_CLASS_TEXT);
        EditText etConsumer = makeEdit(layout, "Consumer Number", InputType.TYPE_CLASS_TEXT);
        EditText etMeterNo = makeEdit(layout, "Meter Number", InputType.TYPE_CLASS_TEXT);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Electricity Meter")
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    ElectricityMeter m = new ElectricityMeter(
                            UUID.randomUUID().toString(), viewModel.getActiveHomeId(),
                            etProvider.getText().toString().trim(), etConsumer.getText().toString().trim(),
                            etMeterNo.getText().toString().trim(), "Digital", "SINGLE_PHASE", 5.0,
                            "Residential", "Monthly", System.currentTimeMillis()
                    );
                    viewModel.saveMeter(m);
                }).show();
    }

    private void showAddReadingDialog() {
        LinearLayout layout = makeDialogLayout();
        EditText etPrev = makeEdit(layout, "Previous Reading (kWh)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etCurr = makeEdit(layout, "Current Reading (kWh)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        CheckBox cbReset = new CheckBox(requireContext());
        cbReset.setText("Authorized meter replacement/reset");
        layout.addView(cbReset);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Record Meter Reading")
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    double prev = parseDouble(etPrev.getText().toString());
                    double curr = parseDouble(etCurr.getText().toString());
                    boolean reset = cbReset.isChecked();
                    double units = ElectricityCalculator.calculateUnitsConsumed(prev, curr, reset);
                    String meterId = meters.isEmpty() ? "default_meter" : meters.get(0).getMeterId();
                    MeterReading r = new MeterReading(
                            UUID.randomUUID().toString(), viewModel.getActiveHomeId(), meterId,
                            prev, curr, units, System.currentTimeMillis(), null, "MANUAL", reset,
                            "", viewModel.getCurrentUserId(), System.currentTimeMillis()
                    );
                    viewModel.saveReading(r);
                }).show();
    }

    private void showAddBillDialog() {
        LinearLayout layout = makeDialogLayout();
        EditText etBillNo = makeEdit(layout, "Bill Number", InputType.TYPE_CLASS_TEXT);
        EditText etUnits = makeEdit(layout, "Units Consumed (kWh)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etAmount = makeEdit(layout, "Total Bill Amount (INR)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Provider Electricity Bill")
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    long now = System.currentTimeMillis();
                    long totalPaise = CurrencyFormatter.rupeesToPaise(etAmount.getText().toString());
                    String meterId = meters.isEmpty() ? "default_meter" : meters.get(0).getMeterId();
                    ElectricityBill bill = new ElectricityBill(
                            UUID.randomUUID().toString(), viewModel.getActiveHomeId(), meterId,
                            etBillNo.getText().toString().trim(), now - 30L * 86400000L, now,
                            parseDouble(etUnits.getText().toString()), totalPaise, 0L, 0L, 0L, 0L,
                            totalPaise, now + 10L * 86400000L, "UNPAID", 0L, null, false, now
                    );
                    viewModel.saveBill(bill);
                }).show();
    }

    private LinearLayout makeDialogLayout() {
        LinearLayout l = new LinearLayout(requireContext());
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        l.setPadding(pad, pad, pad, pad);
        return l;
    }

    private EditText makeEdit(LinearLayout parent, String hint, int inputType) {
        EditText et = new EditText(requireContext());
        et.setHint(hint);
        et.setInputType(inputType);
        parent.addView(et);
        return et;
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
