package com.smarthomemanager.app.presentation.home;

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
import com.smarthomemanager.app.databinding.FragmentFloorRoomBinding;
import com.smarthomemanager.app.domain.model.Floor;
import com.smarthomemanager.app.domain.model.RoomType;
import com.smarthomemanager.app.presentation.home.adapter.FloorAdapter;
import com.smarthomemanager.app.presentation.home.adapter.RoomAdapter;

import java.util.ArrayList;
import java.util.List;

public class FloorRoomFragment extends Fragment {

    private FragmentFloorRoomBinding binding;
    private HomeViewModel viewModel;
    private FloorAdapter floorAdapter;
    private RoomAdapter roomAdapter;
    private String homeId;
    private boolean isOwner;
    private final List<Floor> currentFloors = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentFloorRoomBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        homeId = getArguments() != null ? getArguments().getString("homeId") : "";
        isOwner = getArguments() != null && getArguments().getBoolean("isOwner", false);

        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        floorAdapter = new FloorAdapter(floor -> viewModel.deleteFloor(homeId, floor.getFloorId()));
        roomAdapter = new RoomAdapter(room -> viewModel.deleteRoom(homeId, room.getRoomId()));

        binding.rvFloors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFloors.setAdapter(floorAdapter);
        binding.rvRooms.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRooms.setAdapter(roomAdapter);

        binding.btnAddFloor.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        binding.btnAddRoom.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        binding.btnAddFloor.setOnClickListener(v -> showAddFloorDialog());
        binding.btnAddRoom.setOnClickListener(v -> showAddRoomDialog());

        viewModel.observeFloors(homeId).observe(getViewLifecycleOwner(), floors -> {
            currentFloors.clear();
            if (floors != null) currentFloors.addAll(floors);
            floorAdapter.submitList(floors, isOwner);
        });

        viewModel.observeRooms(homeId).observe(getViewLifecycleOwner(), rooms ->
                roomAdapter.submitList(rooms, isOwner));

        viewModel.getActionState().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.isError() && res.getMessage() != null && binding != null) {
                Snackbar.make(binding.getRoot(), res.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.refreshFloorsAndRooms(homeId);
    }

    private void showAddFloorDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etName = new EditText(requireContext());
        etName.setHint(R.string.hint_floor_name);
        layout.addView(etName);

        EditText etNum = new EditText(requireContext());
        etNum.setHint(R.string.hint_floor_number);
        etNum.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        layout.addView(etNum);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_add_floor)
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    int num = 0;
                    try { num = Integer.parseInt(etNum.getText().toString().trim()); } catch (Exception ignored) {}
                    viewModel.addFloor(homeId, etName.getText().toString(), num);
                })
                .show();
    }

    private void showAddRoomDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etName = new EditText(requireContext());
        etName.setHint(R.string.hint_room_name);
        layout.addView(etName);

        Spinner spType = new Spinner(requireContext());
        String[] types = new String[RoomType.values().length];
        for (int i = 0; i < RoomType.values().length; i++) types[i] = RoomType.values()[i].getLabel();
        spType.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, types));
        layout.addView(spType);

        Spinner spFloor = new Spinner(requireContext());
        String[] floorLabels = new String[Math.max(1, currentFloors.size())];
        if (currentFloors.isEmpty()) {
            floorLabels[0] = "Ground Floor (Default)";
        } else {
            for (int i = 0; i < currentFloors.size(); i++) {
                floorLabels[i] = currentFloors.get(i).getFloorName();
            }
        }
        spFloor.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, floorLabels));
        layout.addView(spFloor);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_add_room)
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_add, (d, w) -> {
                    String floorId = currentFloors.isEmpty()
                            ? "default"
                            : currentFloors.get(spFloor.getSelectedItemPosition()).getFloorId();
                    RoomType type = RoomType.values()[spType.getSelectedItemPosition()];
                    viewModel.addRoom(homeId, floorId, etName.getText().toString(), type, "");
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
