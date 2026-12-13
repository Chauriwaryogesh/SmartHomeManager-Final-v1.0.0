package com.smarthomemanager.app.presentation.operations;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentOperationsListBinding;
import com.smarthomemanager.app.domain.model.MaintenanceRecord;
import com.smarthomemanager.app.domain.model.RecurrenceFrequency;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MaintenanceFragment extends Fragment {

    private FragmentOperationsListBinding binding;
    private OperationsViewModel viewModel;
    private OperationCardAdapter adapter;
    private final Map<String, MaintenanceRecord> recordMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOperationsListBinding.inflate(inflater, container, false);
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
            @Override public void onPrimaryAction(OperationCardItem item) {
                MaintenanceRecord m = recordMap.get(item.id);
                if (m != null) showCompleteDialog(m);
            }
        });
        binding.rvOperations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOperations.setAdapter(adapter);
        binding.fabAddOperation.setOnClickListener(v -> showAddDialog());

        viewModel.observeMaintenance().observe(getViewLifecycleOwner(), list -> {
            recordMap.clear();
            List<OperationCardItem> cards = new ArrayList<>();
            if (list != null) {
                for (MaintenanceRecord m : list) {
                    recordMap.put(m.getMaintenanceId(), m);
                    String action = "COMPLETED".equals(m.getStatus()) ? null : "Complete";
                    cards.add(new OperationCardItem(
                            m.getMaintenanceId(),
                            m.getTitle(),
                            m.getCategory() + " • " + m.getFrequency().getLabel() + " • Est: " + CurrencyFormatter.formatPaise(m.getEstimatedCostPaise()),
                            m.getStatus(),
                            action
                    ));
                }
            }
            binding.tvEmptyOperations.setText("No maintenance schedules yet. Tap + to schedule preventive maintenance.");
            binding.tvEmptyOperations.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(cards);
        });
    }

    private void showAddDialog() {
        LinearLayout l = new LinearLayout(requireContext());
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        l.setPadding(pad, pad, pad, pad);

        EditText etTitle = new EditText(requireContext()); etTitle.setHint("Title (e.g. AC Servicing)"); l.addView(etTitle);
        EditText etCat = new EditText(requireContext()); etCat.setHint("Category (AC, RO Filter, Pest Control...)"); l.addView(etCat);
        EditText etCost = new EditText(requireContext()); etCost.setHint("Estimated Cost (INR)");
        etCost.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); l.addView(etCost);

        Spinner spFreq = new Spinner(requireContext());
        String[] labels = new String[RecurrenceFrequency.values().length];
        for (int i = 0; i < RecurrenceFrequency.values().length; i++) labels[i] = RecurrenceFrequency.values()[i].getLabel();
        spFreq.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, labels));
        l.addView(spFreq);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Schedule Maintenance")
                .setView(l)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    long now = System.currentTimeMillis();
                    MaintenanceRecord m = new MaintenanceRecord(
                            UUID.randomUUID().toString(), viewModel.getActiveHomeId(), null, null,
                            etTitle.getText().toString().trim(), etCat.getText().toString().trim(), "",
                            now + 7L * 86400000L, 0L, RecurrenceFrequency.values()[spFreq.getSelectedItemPosition()],
                            null, "", CurrencyFormatter.rupeesToPaise(etCost.getText().toString()), 0L,
                            "UPCOMING", null, "", now
                    );
                    viewModel.saveMaintenance(m);
                }).show();
    }

    private void showCompleteDialog(MaintenanceRecord m) {
        EditText etActual = new EditText(requireContext());
        etActual.setHint("Actual Service Cost (INR)");
        etActual.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Complete: " + m.getTitle())
                .setView(etActual)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Mark Completed", (d, w) -> {
                    long actual = CurrencyFormatter.rupeesToPaise(etActual.getText().toString());
                    viewModel.completeMaintenance(m, actual);
                    Snackbar.make(binding.getRoot(), "Maintenance completed & linked expense logged.", Snackbar.LENGTH_SHORT).show();
                }).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
