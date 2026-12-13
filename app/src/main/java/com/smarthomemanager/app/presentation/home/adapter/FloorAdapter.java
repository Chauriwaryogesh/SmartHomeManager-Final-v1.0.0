package com.smarthomemanager.app.presentation.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.databinding.ItemSimpleRowBinding;
import com.smarthomemanager.app.domain.model.Floor;

import java.util.ArrayList;
import java.util.List;

public class FloorAdapter extends RecyclerView.Adapter<FloorAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(Floor floor);
    }

    private final List<Floor> items = new ArrayList<>();
    private final OnDeleteListener deleteListener;
    private boolean canManage;

    public FloorAdapter(OnDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void submitList(List<Floor> floors, boolean canManage) {
        items.clear();
        if (floors != null) items.addAll(floors);
        this.canManage = canManage;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemSimpleRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Floor f = items.get(position);
        holder.binding.tvRowTitle.setText(f.getFloorName());
        holder.binding.tvRowSubtitle.setText("Level " + f.getFloorNumber());
        holder.binding.btnRowDelete.setVisibility(canManage ? View.VISIBLE : View.GONE);
        holder.binding.btnRowDelete.setOnClickListener(v -> deleteListener.onDelete(f));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemSimpleRowBinding binding;

        ViewHolder(ItemSimpleRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
