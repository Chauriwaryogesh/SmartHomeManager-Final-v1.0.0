package com.smarthomemanager.app.presentation.electricity;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.ElectricityRepository;
import com.smarthomemanager.app.data.repository.HomeRepository;
import com.smarthomemanager.app.domain.model.ElectricityBill;
import com.smarthomemanager.app.domain.model.ElectricityMeter;
import com.smarthomemanager.app.domain.model.MeterReading;

import java.util.List;

public class ElectricityViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final HomeRepository homeRepository;
    private final ElectricityRepository repository;

    private final MutableLiveData<Resource<String>> statusState = new MutableLiveData<>();

    public ElectricityViewModel(
            AuthRepository authRepository,
            HomeRepository homeRepository,
            ElectricityRepository repository
    ) {
        this.authRepository = authRepository;
        this.homeRepository = homeRepository;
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

    public LiveData<List<ElectricityMeter>> observeMeters() {
        return repository.observeMeters(getActiveHomeId());
    }

    public LiveData<List<MeterReading>> observeReadings() {
        return repository.observeReadings(getActiveHomeId());
    }

    public LiveData<List<ElectricityBill>> observeBills() {
        return repository.observeBills(getActiveHomeId());
    }

    public LiveData<Resource<String>> getStatusState() {
        return statusState;
    }

    public void saveMeter(ElectricityMeter meter) {
        repository.saveMeter(meter, res -> statusState.postValue(
                res.isError() ? Resource.error(res.getMessage(), null) : Resource.success("Meter saved.")));
    }

    public void saveReading(MeterReading reading) {
        repository.saveReading(reading, res -> statusState.postValue(
                res.isError() ? Resource.error(res.getMessage(), null) : Resource.success("Meter reading recorded.")));
    }

    public void saveBill(ElectricityBill bill) {
        repository.saveBill(bill, res -> statusState.postValue(
                res.isError() ? Resource.error(res.getMessage(), null) : Resource.success("Electricity bill saved.")));
    }
}
