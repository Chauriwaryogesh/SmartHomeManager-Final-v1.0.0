package com.smarthomemanager.app.data.repository;

import androidx.annotation.NonNull;

import com.smarthomemanager.app.core.result.Resource;

public interface RepositoryCallback<T> {
    void onResult(@NonNull Resource<T> result);
}
