package com.smarthomemanager.app.presentation.operations;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.databinding.ItemOperationCardBinding;

import java.util.ArrayList;
import java.util.List;

public class OperationCardAdapter extends RecyclerView.Adapter<OperationCardAdapter.ViewHolder> {

    public interface OnItemActionListener {
        void onItemClick(OperationCardItem item);
        void onPrimaryAction(OperationCardItem item);
    }

    private final List<OperationCardItem> items = new ArrayList<>();
    private final OnItemActionListener listener;

    public OperationCardAdapter(OnItemActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<OperationCardItem> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemOperationCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OperationCardItem item = items.get(position);
        holder.binding.tvCardTitle.setText(item.title);
        holder.binding.tvCardSubtitle.setText(item.subtitle);
        holder.binding.chipCardBadge.setText(item.badge);
        if (item.actionLabel != null && !item.actionLabel.isEmpty()) {
            holder.binding.btnCardAction.setVisibility(View.VISIBLE);
            holder.binding.btnCardAction.setText(item.actionLabel);
            holder.binding.btnCardAction.setOnClickListener(v -> listener.onPrimaryAction(item));
        } else {
            holder.binding.btnCardAction.setVisibility(View.GONE);
        }
        holder.binding.getRoot().setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemOperationCardBinding binding;
        ViewHolder(ItemOperationCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
