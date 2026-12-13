package com.smarthomemanager.app.presentation.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.FamilyRepository;
import com.smarthomemanager.app.domain.model.HomeInvitation;
import com.smarthomemanager.app.domain.model.HomeMember;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.model.MemberPermissions;
import com.smarthomemanager.app.domain.usecase.InviteMemberUseCase;

import java.util.List;

public class FamilyViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final FamilyRepository familyRepository;
    private final InviteMemberUseCase inviteMemberUseCase;

    private final MutableLiveData<Resource<HomeInvitation>> inviteState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> memberActionState = new MutableLiveData<>();

    public FamilyViewModel(
            AuthRepository authRepository,
            FamilyRepository familyRepository,
            InviteMemberUseCase inviteMemberUseCase
    ) {
        this.authRepository = authRepository;
        this.familyRepository = familyRepository;
        this.inviteMemberUseCase = inviteMemberUseCase;
    }

    public LiveData<List<HomeMember>> observeMembers(String homeId) {
        return familyRepository.observeMembers(homeId);
    }

    public LiveData<Resource<HomeInvitation>> getInviteState() {
        return inviteState;
    }

    public LiveData<Resource<Void>> getMemberActionState() {
        return memberActionState;
    }

    public String getCurrentUserId() {
        FirebaseUser u = authRepository.getCurrentFirebaseUser();
        return u != null ? u.getUid() : "";
    }

    public void refreshMembers(String homeId) {
        familyRepository.syncMembers(homeId);
    }

    public void inviteMember(String homeId, String homeName, String email, HomeRole role) {
        FirebaseUser u = authRepository.getCurrentFirebaseUser();
        if (u == null) {
            inviteState.setValue(Resource.error("You must be signed in.", null));
            return;
        }
        inviteState.setValue(Resource.loading(null));
        String inviterName = u.getDisplayName() != null ? u.getDisplayName() : "Home Owner";
        inviteMemberUseCase.execute(homeId, homeName, email, role, u.getUid(), inviterName, inviteState::postValue);
    }

    public void updateMemberPermissions(
            String homeId,
            String targetUserId,
            HomeRole newRole,
            MemberPermissions newPermissions
    ) {
        memberActionState.setValue(Resource.loading(null));
        familyRepository.updateMemberPermissions(
                homeId, targetUserId, newRole, newPermissions, getCurrentUserId(), memberActionState::postValue);
    }

    public void removeMember(String homeId, String targetUserId) {
        memberActionState.setValue(Resource.loading(null));
        familyRepository.removeMember(homeId, targetUserId, getCurrentUserId(), memberActionState::postValue);
    }
}
