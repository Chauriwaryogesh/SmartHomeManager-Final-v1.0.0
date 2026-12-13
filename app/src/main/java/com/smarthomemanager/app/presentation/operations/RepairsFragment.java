package com.smarthomemanager.app.presentation.operations;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.FragmentOperationsListBinding;
import com.smarthomemanager.app.domain.calculator.RepairAnalyticsCalculator;
import com.smarthomemanager.app.domain.model.RepairRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RepairsFragment extends Fragment {

    private FragmentOperationsListBinding binding;
    private OperationsViewModel viewModel;
    private OperationCardAdapter adapter;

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
            @Override public void onPrimaryAction(OperationCardItem item) {}
        });
        binding.rvOperations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOperations.setAdapter(adapter);
        binding.fabAddOperation.setOnClickListener(v -> showReportRepairDialog());

        viewModel.observeRepairs().observe(getViewLifecycleOwner(), list -> {
            List<OperationCardItem> cards = new ArrayList<>();
            if (list != null) {
                for (RepairRecord r : list) {
                    cards.add(new OperationCardItem(
                            r.getRepairId(),
                            r.getProblemTitle(),
                            r.getCategory() + " • Tech: " + (r.getTechnicianName() == null ? "Unassigned" : r.getTechnicianName())
                                    + " • Total: " + CurrencyFormatter.formatPaise(r.getTotalCostPaise()),
                            r.getStatus(),
                            null
                    ));
                }
            }
            binding.tvEmptyOperations.setText("No repair tickets logged yet. Tap + to report an issue.");
            binding.tvEmptyOperations.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(cards);
        });
    }

    private void showReportRepairDialog() {
        LinearLayout l = new LinearLayout(requireContext());
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        l.setPadding(pad, pad, pad, pad);

        EditText etTitle = new EditText(requireContext()); etTitle.setHint("Problem Title"); l.addView(etTitle);
        EditText etTech = new EditText(requireContext()); etTech.setHint("Technician Name"); l.addView(etTech);
        EditText etLabour = new EditText(requireContext()); etLabour.setHint("Labour Charges (INR)");
        etLabour.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); l.addView(etLabour);
        EditText etParts = new EditText(requireContext()); etParts.setHint("Parts Charges (INR)");
        etParts.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); l.addView(etParts);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Report Repair / Service Issue")
                .setView(l)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    long now = System.currentTimeMillis();
                    long labour = CurrencyFormatter.rupeesToPaise(etLabour.getText().toString());
                    long parts = CurrencyFormatter.rupeesToPaise(etParts.getText().toString());
                    long total = RepairAnalyticsCalculator.calculateTotalRepairCost(labour, parts, 0L);
                    RepairRecord r = new RepairRecord(
                            UUID.randomUUID().toString(), viewModel.getActiveHomeId(), null, null,
                            etTitle.getText().toString().trim(), "", now, "Appliance Repair",
                            etTech.getText().toString().trim(), "", "", "", "", labour, parts, 0L, total,
                            now, 0L, 0L, null, "REPORTED", viewModel.getCurrentUserId(), now
                    );
                    viewModel.saveRepair(r);
                }).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
