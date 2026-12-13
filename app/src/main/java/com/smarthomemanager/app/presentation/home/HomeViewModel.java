package com.smarthomemanager.app.presentation.home;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.FamilyRepository;
import com.smarthomemanager.app.data.repository.HomeRepository;
import com.smarthomemanager.app.domain.model.ActivityLog;
import com.smarthomemanager.app.domain.model.Floor;
import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.model.HomeInvitation;
import com.smarthomemanager.app.domain.model.RoomItem;
import com.smarthomemanager.app.domain.model.RoomType;
import com.smarthomemanager.app.domain.usecase.CreateHomeUseCase;
import com.smarthomemanager.app.domain.validation.HomeValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

import java.util.List;

public class HomeViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final HomeRepository homeRepository;
    private final FamilyRepository familyRepository;
    private final CreateHomeUseCase createHomeUseCase;

    private final MutableLiveData<Resource<Home>> saveHomeState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> actionState = new MutableLiveData<>();
    private final MutableLiveData<String> activeHomeId = new MutableLiveData<>();

    public HomeViewModel(
            AuthRepository authRepository,
            HomeRepository homeRepository,
            FamilyRepository familyRepository,
            CreateHomeUseCase createHomeUseCase
    ) {
        this.authRepository = authRepository;
        this.homeRepository = homeRepository;
        this.familyRepository = familyRepository;
        this.createHomeUseCase = createHomeUseCase;
        this.activeHomeId.setValue(homeRepository.getActiveHomeId());
    }

    public LiveData<List<Home>> observeHomes() {
        return homeRepository.observeHomes();
    }

    public LiveData<Home> observeHome(String homeId) {
        return homeRepository.observeHome(homeId);
    }

    public LiveData<List<Floor>> observeFloors(String homeId) {
        return homeRepository.observeFloors(homeId);
    }

    public LiveData<List<RoomItem>> observeRooms(String homeId) {
        return homeRepository.observeRooms(homeId);
    }

    public LiveData<List<ActivityLog>> observeActivityLogs(String homeId) {
        return homeRepository.observeActivityLogs(homeId);
    }

    public LiveData<List<HomeInvitation>> observePendingInvitations() {
        return familyRepository.observePendingInvitations();
    }

    public LiveData<String> getActiveHomeId() {
        return activeHomeId;
    }

    public LiveData<Resource<Home>> getSaveHomeState() {
        return saveHomeState;
    }

    public LiveData<Resource<Void>> getActionState() {
        return actionState;
    }

    public String getCurrentUserId() {
        FirebaseUser u = authRepository.getCurrentFirebaseUser();
        return u != null ? u.getUid() : "";
    }

    public void refreshHomesAndInvitations() {
        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        if (user == null) return;
        homeRepository.syncUserHomes(user.getUid(), res -> {
            activeHomeId.postValue(homeRepository.getActiveHomeId());
        });
        if (user.getEmail() != null) {
            familyRepository.syncPendingInvitations(user.getEmail());
        }
    }

    public void switchActiveHome(String homeId) {
        homeRepository.setActiveHomeId(homeId);
        activeHomeId.setValue(homeId);
    }

    public void createHome(Home home, Uri coverPhotoUri) {
        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        if (user == null) {
            saveHomeState.setValue(Resource.error("You must be signed in.", null));
            return;
        }
        saveHomeState.setValue(Resource.loading(null));
        String name = user.getDisplayName() != null ? user.getDisplayName() : "Owner";
        String email = user.getEmail() != null ? user.getEmail() : "";
        createHomeUseCase.execute(home, name, email, coverPhotoUri, saveHomeState::postValue);
    }

    public void updateHome(Home home) {
        ValidationResult check = createHomeUseCase.validate(home);
        if (!check.isValid()) {
            saveHomeState.setValue(Resource.error(check.getErrorMessage(), null));
            return;
        }
        saveHomeState.setValue(Resource.loading(null));
        homeRepository.updateHome(home, getCurrentUserId(), saveHomeState::postValue);
    }

    public void archiveHome(String homeId, boolean archive) {
        actionState.setValue(Resource.loading(null));
        homeRepository.archiveHome(homeId, archive, getCurrentUserId(), actionState::postValue);
    }

    public void deleteHome(String homeId) {
        actionState.setValue(Resource.loading(null));
        homeRepository.deleteHome(homeId, actionState::postValue);
    }

    public void refreshFloorsAndRooms(String homeId) {
        homeRepository.syncFloorsAndRooms(homeId);
    }

    public void addFloor(String homeId, String floorName, int floorNumber) {
        ValidationResult r = HomeValidator.validateFloorName(floorName);
        if (!r.isValid()) {
            actionState.setValue(Resource.error(r.getErrorMessage(), null));
            return;
        }
        homeRepository.addFloor(homeId, floorName, floorNumber, getCurrentUserId(), res -> {
            if (res.isError()) actionState.postValue(Resource.error(res.getMessage(), null));
            else actionState.postValue(Resource.success(null));
        });
    }

    public void deleteFloor(String homeId, String floorId) {
        homeRepository.deleteFloor(homeId, floorId, getCurrentUserId(), actionState::postValue);
    }

    public void addRoom(String homeId, String floorId, String roomName, RoomType type, String description) {
        ValidationResult r = HomeValidator.validateRoomName(roomName);
        if (!r.isValid()) {
            actionState.setValue(Resource.error(r.getErrorMessage(), null));
            return;
        }
        homeRepository.addRoom(homeId, floorId, roomName, type, description, getCurrentUserId(), res -> {
            if (res.isError()) actionState.postValue(Resource.error(res.getMessage(), null));
            else actionState.postValue(Resource.success(null));
        });
    }

    public void deleteRoom(String homeId, String roomId) {
        homeRepository.deleteRoom(homeId, roomId, getCurrentUserId(), actionState::postValue);
    }

    public void refreshActivityLogs(String homeId) {
        homeRepository.syncActivityLogs(homeId);
    }

    public void acceptInvitation(HomeInvitation invitation) {
        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        if (user == null) return;
        String name = user.getDisplayName() != null ? user.getDisplayName() : "Member";
        String email = user.getEmail() != null ? user.getEmail() : "";
        familyRepository.acceptInvitation(invitation, user.getUid(), name, email, res -> {
            actionState.postValue(res);
            if (res.isSuccess()) {
                refreshHomesAndInvitations();
            }
        });
    }

    public void declineInvitation(String invitationId) {
        familyRepository.declineInvitation(invitationId, actionState::postValue);
    }
}
