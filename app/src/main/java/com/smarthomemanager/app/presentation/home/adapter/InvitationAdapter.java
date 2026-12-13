package com.smarthomemanager.app.presentation.home.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.databinding.ItemInvitationBinding;
import com.smarthomemanager.app.domain.model.HomeInvitation;

import java.util.ArrayList;
import java.util.List;

public class InvitationAdapter extends RecyclerView.Adapter<InvitationAdapter.InvViewHolder> {

    public interface OnInvitationActionListener {
        void onAccept(HomeInvitation invitation);
        void onDecline(HomeInvitation invitation);
    }

    private final List<HomeInvitation> items = new ArrayList<>();
    private final OnInvitationActionListener listener;

    public InvitationAdapter(OnInvitationActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<HomeInvitation> invitations) {
        items.clear();
        if (invitations != null) items.addAll(invitations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InvViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInvitationBinding binding = ItemInvitationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new InvViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull InvViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class InvViewHolder extends RecyclerView.ViewHolder {
        private final ItemInvitationBinding binding;

        InvViewHolder(ItemInvitationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HomeInvitation inv, OnInvitationActionListener listener) {
            binding.tvInviteHomeName.setText(inv.getHomeName());
            binding.tvInviteDetails.setText("Invited by " + inv.getInvitedByName() + " as " + inv.getRole().getDisplayName());
            binding.btnAcceptInvite.setOnClickListener(v -> listener.onAccept(inv));
            binding.btnDeclineInvite.setOnClickListener(v -> listener.onDecline(inv));
        }
    }
}
