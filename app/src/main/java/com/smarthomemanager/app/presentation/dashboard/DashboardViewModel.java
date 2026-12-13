package com.smarthomemanager.app.presentation.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.network.NetworkMonitor;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.dao.SyncQueueDao;
import com.smarthomemanager.app.data.repository.AssetRepository;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.HomeRepository;
import com.smarthomemanager.app.data.repository.OperationsRepository;
import com.smarthomemanager.app.data.repository.UserRepository;
import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.model.HomeExpense;
import com.smarthomemanager.app.domain.model.HouseholdTask;
import com.smarthomemanager.app.domain.model.UserProfile;

import java.util.List;

public class DashboardViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final UserRepository userRepository;
    private final HomeRepository homeRepository;
    private final AssetRepository assetRepository;
    private final OperationsRepository operationsRepository;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;

    private final MutableLiveData<Resource<Void>> verificationActionState = new MutableLiveData<>();
    private final MutableLiveData<Boolean> emailVerifiedState = new MutableLiveData<>(false);
    private final MutableLiveData<String> activeHomeIdLive = new MutableLiveData<>();

    public DashboardViewModel(
            AuthRepository authRepository,
            UserRepository userRepository,
            HomeRepository homeRepository,
            AssetRepository assetRepository,
            OperationsRepository operationsRepository,
            SyncQueueDao syncQueueDao,
            NetworkMonitor networkMonitor
    ) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        this.homeRepository = homeRepository;
        this.assetRepository = assetRepository;
        this.operationsRepository = operationsRepository;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;

        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        if (user != null) {
            emailVerifiedState.setValue(user.isEmailVerified());
            userRepository.fetchAndCacheUserProfile(user.getUid(), user.isEmailVerified(), r -> {});
            homeRepository.syncUserHomes(user.getUid(), r ->
                    activeHomeIdLive.postValue(homeRepository.getActiveHomeId()));
        }
        activeHomeIdLive.setValue(homeRepository.getActiveHomeId());
    }

    public LiveData<UserProfile> observeUserProfile() {
        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        if (user == null) return new MutableLiveData<>(null);
        return userRepository.observeUserProfile(user.getUid());
    }

    public LiveData<Home> observeActiveHome() {
        return Transformations.switchMap(activeHomeIdLive, id ->
                id == null ? new MutableLiveData<>(null) : homeRepository.observeHome(id));
    }

    public LiveData<List<Asset>> observeActiveHomeAssets() {
        return Transformations.switchMap(activeHomeIdLive, id ->
                id == null ? new MutableLiveData<>(null) : assetRepository.observeAssets(id));
    }

    public LiveData<List<HouseholdTask>> observeActiveHomeTasks() {
        return Transformations.switchMap(activeHomeIdLive, id ->
                id == null ? new MutableLiveData<>(null) : operationsRepository.observeTasks(id));
    }

    public LiveData<List<HomeExpense>> observeActiveHomeExpenses() {
        return Transformations.switchMap(activeHomeIdLive, id ->
                id == null ? new MutableLiveData<>(null) : operationsRepository.observeExpenses(id));
    }

    public void refreshActiveHomeSelection() { activeHomeIdLive.setValue(homeRepository.getActiveHomeId()); }
    public LiveData<Integer> observePendingSyncCount() { return syncQueueDao.observePendingCount(); }
    public LiveData<Boolean> observeNetworkStatus() { return networkMonitor.getIsConnected(); }
    public LiveData<Boolean> getEmailVerifiedState() { return emailVerifiedState; }
    public LiveData<Resource<Void>> getVerificationActionState() { return verificationActionState; }

    public void resendVerificationEmail() {
        verificationActionState.setValue(Resource.loading(null));
        authRepository.resendEmailVerification(verificationActionState::postValue);
    }

    public void refreshVerificationStatus() {
        authRepository.refreshEmailVerificationStatus(result -> {
            if (result.isSuccess() && result.getData() != null) {
                emailVerifiedState.postValue(result.getData());
            }
        });
    }
}
