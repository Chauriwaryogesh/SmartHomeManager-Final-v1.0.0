package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.InvitationEntity;

import java.util.List;

@Dao
public interface InvitationDao {

    @Query("SELECT * FROM invitations WHERE status = 'PENDING' ORDER BY createdAt DESC")
    LiveData<List<InvitationEntity>> observePendingInvitations();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(InvitationEntity invitation);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<InvitationEntity> invitations);

    @Query("DELETE FROM invitations WHERE invitationId = :invitationId")
    void deleteById(String invitationId);

    @Query("DELETE FROM invitations")
    void clearAll();
}
