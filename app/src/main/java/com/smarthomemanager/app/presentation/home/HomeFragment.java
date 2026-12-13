package com.smarthomemanager.app.presentation.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentHomeBinding;
import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.model.HomeInvitation;
import com.smarthomemanager.app.presentation.home.adapter.HomeAdapter;
import com.smarthomemanager.app.presentation.home.adapter.InvitationAdapter;

import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private HomeAdapter homeAdapter;
    private InvitationAdapter invitationAdapter;
    private List<Home> cachedHomes;
    private String currentActiveId;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        setupRecyclerViews();
        observeData();

        binding.fabAddHome.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_home_to_add_edit_home));

        viewModel.refreshHomesAndInvitations();
    }

    private void setupRecyclerViews() {
        homeAdapter = new HomeAdapter(new HomeAdapter.OnHomeClickListener() {
            @Override
            public void onHomeClick(Home home) {
                Bundle args = new Bundle();
                args.putString("homeId", home.getHomeId());
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_home_to_home_detail, args);
            }

            @Override
            public void onSetActiveClick(Home home) {
                viewModel.switchActiveHome(home.getHomeId());
                Snackbar.make(binding.getRoot(),
                        getString(R.string.switched_home_format, home.getHomeName()),
                        Snackbar.LENGTH_SHORT).show();
            }
        });
        binding.rvHomes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHomes.setAdapter(homeAdapter);

        invitationAdapter = new InvitationAdapter(new InvitationAdapter.OnInvitationActionListener() {
            @Override
            public void onAccept(HomeInvitation invitation) {
                viewModel.acceptInvitation(invitation);
            }

            @Override
            public void onDecline(HomeInvitation invitation) {
                viewModel.declineInvitation(invitation.getInvitationId());
            }
        });
        binding.rvInvitations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvInvitations.setAdapter(invitationAdapter);
    }

    private void observeData() {
        viewModel.observeHomes().observe(getViewLifecycleOwner(), homes -> {
            cachedHomes = homes;
            renderHomes();
        });

        viewModel.getActiveHomeId().observe(getViewLifecycleOwner(), activeId -> {
            currentActiveId = activeId;
            renderHomes();
        });

        viewModel.observePendingInvitations().observe(getViewLifecycleOwner(), invitations -> {
            if (binding == null) return;
            boolean hasInvites = invitations != null && !invitations.isEmpty();
            binding.tvInvitationsHeader.setVisibility(hasInvites ? View.VISIBLE : View.GONE);
            binding.rvInvitations.setVisibility(hasInvites ? View.VISIBLE : View.GONE);
            invitationAdapter.submitList(invitations);
        });

        viewModel.getActionState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || binding == null) return;
            if (resource.isError() && resource.getMessage() != null) {
                Snackbar.make(binding.getRoot(), resource.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void renderHomes() {
        if (binding == null) return;
        boolean empty = cachedHomes == null || cachedHomes.isEmpty();
        binding.tvEmptyHomes.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvHomes.setVisibility(empty ? View.GONE : View.VISIBLE);
        homeAdapter.submitList(cachedHomes, currentActiveId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
