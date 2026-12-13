package com.smarthomemanager.app.presentation.operations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentOperationsListBinding;
import com.smarthomemanager.app.domain.model.AppNotification;

import java.util.ArrayList;
import java.util.List;

public class NotificationCenterFragment extends Fragment {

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

        binding.fabAddOperation.setVisibility(View.GONE);
        adapter = new OperationCardAdapter(new OperationCardAdapter.OnItemActionListener() {
            @Override public void onItemClick(OperationCardItem item) { viewModel.markNotificationRead(item.id); }
            @Override public void onPrimaryAction(OperationCardItem item) { viewModel.markNotificationRead(item.id); }
        });
        binding.rvOperations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOperations.setAdapter(adapter);

        viewModel.observeNotifications().observe(getViewLifecycleOwner(), list -> {
            List<OperationCardItem> cards = new ArrayList<>();
            if (list != null) {
                for (AppNotification n : list) {
                    cards.add(new OperationCardItem(
                            n.getNotificationId(), n.getTitle(), n.getMessage(),
                            n.isRead() ? "READ" : "UNREAD", n.isRead() ? null : "Mark Read"
                    ));
                }
            }
            binding.tvEmptyOperations.setText("You're all caught up — no notifications right now.");
            binding.tvEmptyOperations.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(cards);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
