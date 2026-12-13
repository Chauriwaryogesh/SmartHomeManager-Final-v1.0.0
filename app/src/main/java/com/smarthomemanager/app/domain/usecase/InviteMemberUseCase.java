package com.smarthomemanager.app.domain.usecase;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.FamilyRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.domain.model.HomeInvitation;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.validation.AuthValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

public class InviteMemberUseCase {

    private final FamilyRepository familyRepository;

    public InviteMemberUseCase(FamilyRepository familyRepository) {
        this.familyRepository = familyRepository;
    }

    public void execute(
            String homeId,
            String homeName,
            String inviteeEmail,
            HomeRole role,
            String inviterUid,
            String inviterName,
            RepositoryCallback<HomeInvitation> callback
    ) {
        ValidationResult emailResult = AuthValidator.validateEmail(inviteeEmail);
        if (!emailResult.isValid()) {
            callback.onResult(Resource.error(emailResult.getErrorMessage(), null));
            return;
        }
        if (role == null || role == HomeRole.OWNER) {
            callback.onResult(Resource.error("Select Family Member, Caretaker, or Viewer role.", null));
            return;
        }
        familyRepository.inviteMember(homeId, homeName, inviteeEmail, role, inviterUid, inviterName, callback);
    }
}
