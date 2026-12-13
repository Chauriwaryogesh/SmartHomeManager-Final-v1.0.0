package com.smarthomemanager.app.presentation.operations;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.core.di.ViewModelFactory;
import com.smarthomemanager.app.databinding.FragmentOperationsListBinding;
import com.smarthomemanager.app.domain.model.HomeDocument;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DocumentsFragment extends Fragment {

    private FragmentOperationsListBinding binding;
    private OperationsViewModel viewModel;
    private OperationCardAdapter adapter;
    private final Map<String, HomeDocument> docMap = new HashMap<>();

    private final ActivityResultLauncher<String[]> filePicker =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    String mime = requireContext().getContentResolver().getType(uri);
                    String name = uri.getLastPathSegment() != null ? uri.getLastPathSegment() : "document.pdf";
                    viewModel.uploadDocument("documents", name, mime == null ? "application/pdf" : mime, uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOperationsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ViewModelFactory factory = new ViewModelFactory(
                ((SmartHomeApplication) requireActivity().getApplication()).getAppContainer());
        viewModel = new ViewModelProvider(this, factory).get(OperationsViewModel.class);

        adapter = new OperationCardAdapter(new OperationCardAdapter.OnItemActionListener() {
            @Override
            public void onItemClick(OperationCardItem item) {
                HomeDocument doc = docMap.get(item.id);
                if (doc != null && !doc.getDownloadUrl().isEmpty()) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(doc.getDownloadUrl())));
                }
            }

            @Override
            public void onPrimaryAction(OperationCardItem item) {
                HomeDocument doc = docMap.get(item.id);
                if (doc != null) viewModel.deleteDocument(doc);
            }
        });
        binding.rvOperations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOperations.setAdapter(adapter);
        binding.fabAddOperation.setOnClickListener(v ->
                filePicker.launch(new String[]{"application/pdf", "image/jpeg", "image/png"}));

        viewModel.observeDocuments().observe(getViewLifecycleOwner(), docs -> {
            docMap.clear();
            List<OperationCardItem> cards = new ArrayList<>();
            if (docs != null) {
                for (HomeDocument d : docs) {
                    docMap.put(d.getDocumentId(), d);
                    cards.add(new OperationCardItem(
                            d.getDocumentId(), d.getFileName(),
                            d.getCategory() + " • " + d.getFileType(),
                            "STORED", "Delete"
                    ));
                }
            }
            binding.tvEmptyOperations.setText("No documents uploaded yet. Tap + to upload PDF invoices, manuals, or warranties.");
            binding.tvEmptyOperations.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(cards);
        });

        viewModel.getFeedbackState().observe(getViewLifecycleOwner(), res -> {
            if (res == null || binding == null) return;
            String msg = res.isError() ? res.getMessage() : res.getData();
            if (msg != null) Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
