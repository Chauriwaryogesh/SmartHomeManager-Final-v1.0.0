package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.UserEntity;

@Dao
public interface UserDao {

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    LiveData<UserEntity> observeUser(String uid);

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    UserEntity getUserSync(String uid);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(UserEntity user);

    @Query("DELETE FROM users WHERE uid = :uid")
    void deleteByUid(String uid);

    @Query("DELETE FROM users")
    void clearAll();
}
