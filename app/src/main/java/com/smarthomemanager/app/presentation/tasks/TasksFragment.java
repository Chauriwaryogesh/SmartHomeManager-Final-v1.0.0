package com.smarthomemanager.app.presentation.tasks;

import android.os.Bundle;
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
import com.smarthomemanager.app.databinding.FragmentTasksBinding;
import com.smarthomemanager.app.domain.calculator.RecurrenceEngine;
import com.smarthomemanager.app.domain.model.HouseholdTask;
import com.smarthomemanager.app.domain.model.RecurrenceFrequency;
import com.smarthomemanager.app.presentation.operations.OperationCardAdapter;
import com.smarthomemanager.app.presentation.operations.OperationCardItem;
import com.smarthomemanager.app.presentation.operations.OperationsViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TasksFragment extends Fragment {

    private FragmentTasksBinding binding;
    private OperationsViewModel viewModel;
    private OperationCardAdapter adapter;
    private final Map<String, HouseholdTask> taskMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTasksBinding.inflate(inflater, container, false);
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
                HouseholdTask t = taskMap.get(item.id);
                if (t != null) {
                    viewModel.completeTask(t, "Completed via app");
                }
            }
        });
        binding.rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTasks.setAdapter(adapter);

        binding.fabAddTask.setOnClickListener(v -> {
            if (viewModel.getActiveHomeId().isEmpty()) {
                Snackbar.make(binding.getRoot(), R.string.select_home_first, Snackbar.LENGTH_LONG).show();
                return;
            }
            showAddTaskDialog();
        });

        viewModel.observeTasks().observe(getViewLifecycleOwner(), tasks -> {
            taskMap.clear();
            List<OperationCardItem> cards = new ArrayList<>();
            long now = System.currentTimeMillis();
            int completed = 0;
            if (tasks != null) {
                for (HouseholdTask t : tasks) {
                    taskMap.put(t.getTaskId(), t);
                    if ("COMPLETED".equalsIgnoreCase(t.getStatus())) completed++;
                    String badge = t.isOverdue(now) ? "OVERDUE" : t.getStatus();
                    String action = "COMPLETED".equalsIgnoreCase(t.getStatus()) ? null : "Done";
                    cards.add(new OperationCardItem(
                            t.getTaskId(),
                            t.getTitle(),
                            t.getCategory() + " • " + t.getPriority() + " • " + t.getRecurrence().getLabel(),
                            badge,
                            action
                    ));
                }
            }
            int total = tasks == null ? 0 : tasks.size();
            binding.tvTaskSummary.setText("Tasks: " + completed + " / " + total + " completed");
            binding.tvEmptyTasks.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(cards);
        });
    }

    private void showAddTaskDialog() {
        LinearLayout l = new LinearLayout(requireContext());
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        l.setPadding(pad, pad, pad, pad);

        EditText etTitle = new EditText(requireContext()); etTitle.setHint("Task Title (e.g. Pay Electricity Bill)"); l.addView(etTitle);
        EditText etCat = new EditText(requireContext()); etCat.setHint("Category (Cleaning, Bills, Grocery...)"); l.addView(etCat);

        Spinner spPriority = new Spinner(requireContext());
        String[] priorities = new String[]{"LOW", "MEDIUM", "HIGH", "URGENT"};
        spPriority.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, priorities));
        l.addView(spPriority);

        Spinner spRecurrence = new Spinner(requireContext());
        String[] recs = new String[RecurrenceFrequency.values().length];
        for (int i = 0; i < RecurrenceFrequency.values().length; i++) recs[i] = RecurrenceFrequency.values()[i].getLabel();
        spRecurrence.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, recs));
        l.addView(spRecurrence);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Create Household Task")
                .setView(l)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    long now = System.currentTimeMillis();
                    long due = now + 86400000L;
                    String seriesId = UUID.randomUUID().toString();
                    String taskId = RecurrenceEngine.deterministicOccurrenceId(seriesId, due);
                    HouseholdTask t = new HouseholdTask(
                            taskId, seriesId, viewModel.getActiveHomeId(),
                            etTitle.getText().toString().trim(), "", etCat.getText().toString().trim(),
                            priorities[spPriority.getSelectedItemPosition()], viewModel.getCurrentUserId(),
                            now, due, "18:00", RecurrenceFrequency.values()[spRecurrence.getSelectedItemPosition()],
                            "PENDING", 0L, null, viewModel.getCurrentUserId(), now
                    );
                    viewModel.saveTask(t);
                }).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
