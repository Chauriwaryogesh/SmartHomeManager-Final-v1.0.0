package com.smarthomemanager.app.presentation.assets;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.databinding.ItemAssetBinding;
import com.smarthomemanager.app.domain.model.Asset;

import java.util.ArrayList;
import java.util.List;

public class AssetAdapter extends RecyclerView.Adapter<AssetAdapter.ViewHolder> {

    public interface OnAssetClickListener {
        void onAssetClick(Asset asset);
    }

    private final List<Asset> items = new ArrayList<>();
    private final OnAssetClickListener listener;

    public AssetAdapter(OnAssetClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Asset> assets) {
        items.clear();
        if (assets != null) items.addAll(assets);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemAssetBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Asset a = items.get(position);
        long now = System.currentTimeMillis();
        holder.binding.tvAssetName.setText(a.getAssetName());
        holder.binding.tvAssetMeta.setText(a.getCategory().getLabel() + " • " + a.getBrand()
                + (a.getSerialNumber().isEmpty() ? "" : " • S/N: " + a.getSerialNumber()));
        holder.binding.tvAssetPrice.setText(CurrencyFormatter.formatPaise(a.getPurchasePricePaise())
                + " (Est: " + CurrencyFormatter.formatPaise(a.calculateDepreciatedValuePaise(now, 0.10)) + ")");
        holder.binding.chipAssetStatus.setText(a.isWarrantyActive(now) ? "Under Warranty" : a.getStatus().getLabel());
        holder.binding.getRoot().setOnClickListener(v -> listener.onAssetClick(a));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAssetBinding binding;
        ViewHolder(ItemAssetBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
