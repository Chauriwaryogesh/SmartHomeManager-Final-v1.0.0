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
import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentOperationsListBinding;
import com.smarthomemanager.app.domain.model.Appliance;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AppliancesFragment extends Fragment {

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
        binding.fabAddOperation.setOnClickListener(v -> showAddApplianceDialog());

        viewModel.observeAppliances().observe(getViewLifecycleOwner(), list -> {
            List<OperationCardItem> cards = new ArrayList<>();
            long now = System.currentTimeMillis();
            if (list != null) {
                for (Appliance a : list) {
                    String badge = a.getWarrantyEnd() >= now ? "In Warranty" : "Out of Warranty";
                    cards.add(new OperationCardItem(
                            a.getApplianceId(),
                            a.getName() + " (" + a.getApplianceType() + ")",
                            a.getBrand() + " " + a.getModel() + " • Service every " + a.getServiceIntervalDays() + "d",
                            badge,
                            null
                    ));
                }
            }
            binding.tvEmptyOperations.setText("No appliances registered yet. Tap + to add one.");
            binding.tvEmptyOperations.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(cards);
        });

        viewModel.getFeedbackState().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.getData() != null && binding != null) {
                Snackbar.make(binding.getRoot(), res.getData(), Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddApplianceDialog() {
        LinearLayout l = new LinearLayout(requireContext());
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        l.setPadding(pad, pad, pad, pad);

        EditText etName = new EditText(requireContext()); etName.setHint("Appliance Name (e.g. Living Room AC)"); l.addView(etName);
        EditText etType = new EditText(requireContext()); etType.setHint("Type (AC, Fridge, Washing Machine...)"); l.addView(etType);
        EditText etBrand = new EditText(requireContext()); etBrand.setHint("Brand"); l.addView(etBrand);
        EditText etInterval = new EditText(requireContext()); etInterval.setHint("Service Interval (days, e.g. 180)");
        etInterval.setInputType(InputType.TYPE_CLASS_NUMBER); l.addView(etInterval);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Appliance")
                .setView(l)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    long now = System.currentTimeMillis();
                    int days = 180;
                    try { days = Integer.parseInt(etInterval.getText().toString().trim()); } catch (Exception ignored) {}
                    Appliance a = new Appliance(
                            UUID.randomUUID().toString(), viewModel.getActiveHomeId(),
                            etName.getText().toString().trim(), etType.getText().toString().trim(),
                            etBrand.getText().toString().trim(), "", "", null, now, 0L,
                            now + 365L * 86400000L, now, "", "", days, now, now + days * 86400000L,
                            "GOOD", null, "", "ACTIVE", now
                    );
                    viewModel.saveAppliance(a);
                }).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
