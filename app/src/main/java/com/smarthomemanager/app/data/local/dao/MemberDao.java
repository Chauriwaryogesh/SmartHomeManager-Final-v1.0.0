package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.MemberEntity;

import java.util.List;

@Dao
public interface MemberDao {

    @Query("SELECT * FROM home_members WHERE homeId = :homeId ORDER BY role ASC, displayName ASC")
    LiveData<List<MemberEntity>> observeMembers(String homeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(MemberEntity member);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<MemberEntity> members);

    @Query("DELETE FROM home_members WHERE homeId = :homeId AND userId = :userId")
    void deleteMember(String homeId, String userId);

    @Query("DELETE FROM home_members WHERE homeId = :homeId")
    void deleteByHomeId(String homeId);

    @Query("DELETE FROM home_members")
    void clearAll();
}
