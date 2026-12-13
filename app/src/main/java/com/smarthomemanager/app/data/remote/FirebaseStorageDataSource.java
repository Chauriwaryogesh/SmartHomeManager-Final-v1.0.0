package com.smarthomemanager.app.data.remote;

import android.net.Uri;

import com.google.android.gms.tasks.Task;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;

public class FirebaseStorageDataSource {

    private final FirebaseStorage storage;

    public FirebaseStorageDataSource(FirebaseStorage storage) {
        this.storage = storage;
    }

    public Task<Uri> uploadProfilePhoto(String uid, Uri imageUri) {
        StorageReference ref = storage.getReference()
                .child("users").child(uid).child("profile").child("avatar.jpg");
        return uploadFile(ref, imageUri, "image/jpeg");
    }

    public Task<Uri> uploadHomeCoverPhoto(String homeId, Uri imageUri) {
        StorageReference ref = storage.getReference()
                .child("homes").child(homeId).child("cover").child("cover.jpg");
        return uploadFile(ref, imageUri, "image/jpeg");
    }

    public Task<Uri> uploadHomeFile(String homeId, String category, String fileName, Uri fileUri, String mimeType) {
        StorageReference ref = storage.getReference()
                .child("homes").child(homeId).child(category).child(fileName);
        return uploadFile(ref, fileUri, mimeType);
    }

    public Task<Void> deleteByPath(String storagePath) {
        return storage.getReference().child(storagePath).delete();
    }

    private Task<Uri> uploadFile(StorageReference ref, Uri uri, String mimeType) {
        StorageMetadata metadata = new StorageMetadata.Builder()
                .setContentType(mimeType == null ? "application/octet-stream" : mimeType)
                .build();
        return ref.putFile(uri, metadata).continueWithTask(task -> {
            if (!task.isSuccessful() && task.getException() != null) {
                throw task.getException();
            }
            return ref.getDownloadUrl();
        });
    }
}
