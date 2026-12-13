package com.smarthomemanager.app.presentation.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.databinding.ItemSimpleRowBinding;
import com.smarthomemanager.app.domain.model.ActivityLog;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ActivityLogAdapter extends RecyclerView.Adapter<ActivityLogAdapter.ViewHolder> {

    private final List<ActivityLog> items = new ArrayList<>();
    private final DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);

    public void submitList(List<ActivityLog> logs) {
        items.clear();
        if (logs != null) items.addAll(logs);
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
        ActivityLog log = items.get(position);
        holder.binding.tvRowTitle.setText(log.getDetails());
        holder.binding.tvRowSubtitle.setText(log.getAction() + " • " + dateFormat.format(new Date(log.getTimestamp())));
        holder.binding.btnRowDelete.setVisibility(View.GONE);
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
