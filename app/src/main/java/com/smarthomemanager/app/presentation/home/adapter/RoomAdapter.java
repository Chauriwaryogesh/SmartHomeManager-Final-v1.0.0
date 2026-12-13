package com.smarthomemanager.app.presentation.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.databinding.ItemSimpleRowBinding;
import com.smarthomemanager.app.domain.model.RoomItem;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(RoomItem room);
    }

    private final List<RoomItem> items = new ArrayList<>();
    private final OnDeleteListener deleteListener;
    private boolean canManage;

    public RoomAdapter(OnDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void submitList(List<RoomItem> rooms, boolean canManage) {
        items.clear();
        if (rooms != null) items.addAll(rooms);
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
        RoomItem r = items.get(position);
        holder.binding.tvRowTitle.setText(r.getRoomName());
        holder.binding.tvRowSubtitle.setText(r.getRoomType().getLabel());
        holder.binding.btnRowDelete.setVisibility(canManage ? View.VISIBLE : View.GONE);
        holder.binding.btnRowDelete.setOnClickListener(v -> deleteListener.onDelete(r));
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
