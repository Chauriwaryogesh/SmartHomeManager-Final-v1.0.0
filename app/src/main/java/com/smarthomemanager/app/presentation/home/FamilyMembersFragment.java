package com.smarthomemanager.app.presentation.home;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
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
import com.smarthomemanager.app.databinding.FragmentFamilyMembersBinding;
import com.smarthomemanager.app.domain.model.HomeMember;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.model.MemberPermissions;
import com.smarthomemanager.app.presentation.home.adapter.MemberAdapter;

public class FamilyMembersFragment extends Fragment {

    private FragmentFamilyMembersBinding binding;
    private FamilyViewModel viewModel;
    private MemberAdapter adapter;
    private String homeId;
    private String homeName;
    private boolean isOwner;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentFamilyMembersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        homeId = getArguments() != null ? getArguments().getString("homeId") : "";
        homeName = getArguments() != null ? getArguments().getString("homeName") : "";
        isOwner = getArguments() != null && getArguments().getBoolean("isOwner", false);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(FamilyViewModel.class);

        adapter = new MemberAdapter(member -> {
            if (isOwner && member.getRole() != HomeRole.OWNER) {
                showManageMemberDialog(member);
            }
        });
        binding.rvMembers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMembers.setAdapter(adapter);

        binding.fabInviteMember.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        binding.fabInviteMember.setOnClickListener(v -> showInviteDialog());

        viewModel.observeMembers(homeId).observe(getViewLifecycleOwner(), members ->
                adapter.submitList(members));

        viewModel.getInviteState().observe(getViewLifecycleOwner(), res -> {
            if (res == null || binding == null) return;
            if (res.isSuccess()) {
                Snackbar.make(binding.getRoot(), R.string.invitation_sent, Snackbar.LENGTH_SHORT).show();
            } else if (res.isError() && res.getMessage() != null) {
                Snackbar.make(binding.getRoot(), res.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getMemberActionState().observe(getViewLifecycleOwner(), res -> {
            if (res == null || binding == null) return;
            if (res.isSuccess()) {
                Snackbar.make(binding.getRoot(), R.string.member_updated, Snackbar.LENGTH_SHORT).show();
            } else if (res.isError() && res.getMessage() != null) {
                Snackbar.make(binding.getRoot(), res.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.refreshMembers(homeId);
    }

    private void showInviteDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etEmail = new EditText(requireContext());
        etEmail.setHint(R.string.hint_email);
        etEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        layout.addView(etEmail);

        HomeRole[] invitableRoles = new HomeRole[]{HomeRole.FAMILY_MEMBER, HomeRole.CARETAKER, HomeRole.VIEWER};
        String[] labels = new String[]{
                HomeRole.FAMILY_MEMBER.getDisplayName(),
                HomeRole.CARETAKER.getDisplayName(),
                HomeRole.VIEWER.getDisplayName()
        };
        Spinner spRole = new Spinner(requireContext());
        spRole.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, labels));
        layout.addView(spRole);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_invite_member)
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_send_invite, (d, w) -> {
                    HomeRole chosen = invitableRoles[spRole.getSelectedItemPosition()];
                    viewModel.inviteMember(homeId, homeName, etEmail.getText().toString(), chosen);
                })
                .show();
    }

    private void showManageMemberDialog(HomeMember member) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        HomeRole[] editableRoles = new HomeRole[]{HomeRole.FAMILY_MEMBER, HomeRole.CARETAKER, HomeRole.VIEWER};
        String[] labels = new String[]{
                HomeRole.FAMILY_MEMBER.getDisplayName(),
                HomeRole.CARETAKER.getDisplayName(),
                HomeRole.VIEWER.getDisplayName()
        };
        Spinner spRole = new Spinner(requireContext());
        spRole.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, labels));
        for (int i = 0; i < editableRoles.length; i++) {
            if (editableRoles[i] == member.getRole()) spRole.setSelection(i);
        }
        layout.addView(spRole);

        MemberPermissions p = member.getPermissions();
        CheckBox cbAssets = makeCheck("Manage Assets & Appliances", p.canManageAssets);
        CheckBox cbReadings = makeCheck("Add Electricity Readings", p.canAddElectricityReadings);
        CheckBox cbFinancials = makeCheck("View Bills & Expenses", p.canViewFinancials);
        CheckBox cbMaintenance = makeCheck("Manage Maintenance & Repairs", p.canManageMaintenance);
        CheckBox cbDocs = makeCheck("Upload Documents", p.canUploadDocuments);

        layout.addView(cbAssets);
        layout.addView(cbReadings);
        layout.addView(cbFinancials);
        layout.addView(cbMaintenance);
        layout.addView(cbDocs);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(member.getDisplayName())
                .setView(layout)
                .setNeutralButton(R.string.action_remove_member, (d, w) ->
                        viewModel.removeMember(homeId, member.getUserId()))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_update, (d, w) -> {
                    HomeRole role = editableRoles[spRole.getSelectedItemPosition()];
                    MemberPermissions updated = new MemberPermissions(
                            cbAssets.isChecked(),
                            p.canManageElectricity,
                            cbReadings.isChecked(),
                            cbFinancials.isChecked(),
                            p.canManageExpenses,
                            cbMaintenance.isChecked(),
                            cbMaintenance.isChecked(),
                            cbDocs.isChecked()
                    );
                    viewModel.updateMemberPermissions(homeId, member.getUserId(), role, updated);
                })
                .show();
    }

    private CheckBox makeCheck(String label, boolean checked) {
        CheckBox cb = new CheckBox(requireContext());
        cb.setText(label);
        cb.setChecked(checked);
        return cb;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
