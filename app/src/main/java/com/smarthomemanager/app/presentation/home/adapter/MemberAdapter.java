package com.smarthomemanager.app.presentation.home.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.databinding.ItemMemberBinding;
import com.smarthomemanager.app.domain.model.HomeMember;

import java.util.ArrayList;
import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {

    public interface OnMemberClickListener {
        void onMemberClick(HomeMember member);
    }

    private final List<HomeMember> items = new ArrayList<>();
    private final OnMemberClickListener listener;

    public MemberAdapter(OnMemberClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<HomeMember> members) {
        items.clear();
        if (members != null) items.addAll(members);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemMemberBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HomeMember m = items.get(position);
        holder.binding.tvMemberName.setText(m.getDisplayName());
        holder.binding.tvMemberEmail.setText(m.getEmail());
        holder.binding.chipMemberRole.setText(m.getRole().getDisplayName());
        holder.binding.getRoot().setOnClickListener(v -> listener.onMemberClick(m));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemMemberBinding binding;

        ViewHolder(ItemMemberBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
