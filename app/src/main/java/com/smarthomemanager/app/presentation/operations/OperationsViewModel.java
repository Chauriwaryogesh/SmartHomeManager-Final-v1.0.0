package com.smarthomemanager.app.presentation.operations;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AssetRepository;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.ElectricityRepository;
import com.smarthomemanager.app.data.repository.HomeRepository;
import com.smarthomemanager.app.data.repository.OperationsRepository;
import com.smarthomemanager.app.domain.model.AppNotification;
import com.smarthomemanager.app.domain.model.Appliance;
import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.model.ElectricityBill;
import com.smarthomemanager.app.domain.model.HomeDocument;
import com.smarthomemanager.app.domain.model.HomeExpense;
import com.smarthomemanager.app.domain.model.HouseholdTask;
import com.smarthomemanager.app.domain.model.MaintenanceRecord;
import com.smarthomemanager.app.domain.model.RepairRecord;

import java.util.List;

public class OperationsViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final HomeRepository homeRepository;
    private final AssetRepository assetRepository;
    private final ElectricityRepository electricityRepository;
    private final OperationsRepository repository;

    private final MutableLiveData<Resource<String>> feedbackState = new MutableLiveData<>();

    public OperationsViewModel(
            AuthRepository authRepository,
            HomeRepository homeRepository,
            AssetRepository assetRepository,
            ElectricityRepository electricityRepository,
            OperationsRepository repository
    ) {
        this.authRepository = authRepository;
        this.homeRepository = homeRepository;
        this.assetRepository = assetRepository;
        this.electricityRepository = electricityRepository;
        this.repository = repository;
    }

    public String getActiveHomeId() {
        String id = homeRepository.getActiveHomeId();
        return id == null ? "" : id;
    }

    public String getCurrentUserId() {
        FirebaseUser u = authRepository.getCurrentFirebaseUser();
        return u != null ? u.getUid() : "";
    }

    public LiveData<List<Asset>> observeAssets() { return assetRepository.observeAssets(getActiveHomeId()); }
    public LiveData<List<ElectricityBill>> observeBills() { return electricityRepository.observeBills(getActiveHomeId()); }
    public LiveData<List<Appliance>> observeAppliances() { return repository.observeAppliances(getActiveHomeId()); }
    public LiveData<List<MaintenanceRecord>> observeMaintenance() { return repository.observeMaintenance(getActiveHomeId()); }
    public LiveData<List<RepairRecord>> observeRepairs() { return repository.observeRepairs(getActiveHomeId()); }
    public LiveData<List<HouseholdTask>> observeTasks() { return repository.observeTasks(getActiveHomeId()); }
    public LiveData<List<HomeExpense>> observeExpenses() { return repository.observeExpenses(getActiveHomeId()); }
    public LiveData<List<HomeExpense>> observeAllHomesExpenses() { return repository.observeAllHomesExpenses(); }
    public LiveData<List<HomeDocument>> observeDocuments() { return repository.observeDocuments(getActiveHomeId()); }
    public LiveData<List<AppNotification>> observeNotifications() { return repository.observeNotifications(); }
    public LiveData<Resource<String>> getFeedbackState() { return feedbackState; }

    public void saveAppliance(Appliance a) {
        repository.saveAppliance(a, res -> feedbackState.postValue(Resource.success("Appliance saved.")));
    }

    public void saveMaintenance(MaintenanceRecord m) {
        repository.saveMaintenance(m, res -> feedbackState.postValue(Resource.success("Maintenance scheduled.")));
    }

    public void completeMaintenance(MaintenanceRecord m, long actualCostPaise) {
        repository.completeMaintenance(m, actualCostPaise, res -> feedbackState.postValue(Resource.success("Maintenance completed.")));
    }

    public void saveRepair(RepairRecord r) {
        repository.saveRepair(r, res -> feedbackState.postValue(Resource.success("Repair record updated.")));
    }

    public void saveTask(HouseholdTask t) {
        repository.saveTask(t, res -> feedbackState.postValue(Resource.success("Household task saved.")));
    }

    public void completeTask(HouseholdTask t, String notes) {
        repository.completeTask(t, notes, res -> feedbackState.postValue(Resource.success("Task marked completed.")));
    }

    public void saveExpense(HomeExpense e) {
        repository.saveExpense(e, res -> feedbackState.postValue(Resource.success("Expense recorded.")));
    }

    public void uploadDocument(String category, String fileName, String mimeType, Uri uri) {
        repository.uploadDocument(getActiveHomeId(), category, fileName, mimeType, uri, getCurrentUserId(), res -> {
            if (res.isError()) feedbackState.postValue(Resource.error(res.getMessage(), null));
            else feedbackState.postValue(Resource.success("Document uploaded."));
        });
    }

    public void deleteDocument(HomeDocument doc) {
        repository.deleteDocument(doc, res -> feedbackState.postValue(Resource.success("Document deleted.")));
    }

    public void markNotificationRead(String id) {
        repository.markNotificationRead(id);
    }
}
