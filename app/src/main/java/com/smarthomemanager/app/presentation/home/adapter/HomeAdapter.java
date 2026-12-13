package com.smarthomemanager.app.presentation.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.R;
import com.smarthomemanager.app.databinding.ItemHomeBinding;
import com.smarthomemanager.app.domain.model.Home;

import java.util.ArrayList;
import java.util.List;

public class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.HomeViewHolder> {

    public interface OnHomeClickListener {
        void onHomeClick(Home home);
        void onSetActiveClick(Home home);
    }

    private final List<Home> items = new ArrayList<>();
    private final OnHomeClickListener listener;
    private String activeHomeId;

    public HomeAdapter(OnHomeClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Home> homes, String activeId) {
        items.clear();
        if (homes != null) items.addAll(homes);
        this.activeHomeId = activeId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HomeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHomeBinding binding = ItemHomeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new HomeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeViewHolder holder, int position) {
        Home home = items.get(position);
        boolean isActive = home.getHomeId().equals(activeHomeId);
        holder.bind(home, isActive, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HomeViewHolder extends RecyclerView.ViewHolder {
        private final ItemHomeBinding binding;

        HomeViewHolder(ItemHomeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Home home, boolean isActive, OnHomeClickListener listener) {
            binding.tvHomeName.setText(home.getHomeName());
            binding.tvHomeMeta.setText(home.getHomeType().getLabel() + " • " + home.getFormattedLocation());
            binding.tvHomeStats.setText(binding.getRoot().getContext().getString(
                    R.string.home_stats_format, home.getFloorsCount(), home.getRoomsCount()));
            binding.chipActiveBadge.setVisibility(isActive ? View.VISIBLE : View.GONE);
            binding.chipArchivedBadge.setVisibility(home.isArchived() ? View.VISIBLE : View.GONE);
            binding.btnSwitchHome.setVisibility(isActive || home.isArchived() ? View.GONE : View.VISIBLE);

            binding.getRoot().setOnClickListener(v -> listener.onHomeClick(home));
            binding.btnSwitchHome.setOnClickListener(v -> listener.onSetActiveClick(home));
        }
    }
}
