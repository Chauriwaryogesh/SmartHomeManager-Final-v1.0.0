package com.smarthomemanager.app.presentation.home;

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
import com.smarthomemanager.app.databinding.FragmentActivityLogBinding;
import com.smarthomemanager.app.presentation.home.adapter.ActivityLogAdapter;

public class ActivityLogFragment extends Fragment {

    private FragmentActivityLogBinding binding;
    private HomeViewModel viewModel;
    private ActivityLogAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentActivityLogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String homeId = getArguments() != null ? getArguments().getString("homeId") : "";
        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        adapter = new ActivityLogAdapter();
        binding.rvActivityLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvActivityLogs.setAdapter(adapter);

        viewModel.observeActivityLogs(homeId).observe(getViewLifecycleOwner(), logs -> {
            if (binding == null) return;
            boolean empty = logs == null || logs.isEmpty();
            binding.tvEmptyLogs.setVisibility(empty ? View.VISIBLE : View.GONE);
            adapter.submitList(logs);
        });

        viewModel.refreshActivityLogs(homeId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
