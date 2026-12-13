package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.HomeDocument;

@Entity(tableName = "documents")
public class DocumentEntity {
    @PrimaryKey @NonNull public String documentId;
    @NonNull public String homeId;
    @NonNull public String fileName;
    @NonNull public String fileType;
    @NonNull public String storagePath;
    @NonNull public String downloadUrl;
    @NonNull public String category;
    @Nullable public String linkedEntityType;
    @Nullable public String linkedEntityId;
    @NonNull public String uploadedBy;
    public long uploadedAt;

    public DocumentEntity(
            @NonNull String documentId, @NonNull String homeId, @NonNull String fileName,
            @NonNull String fileType, @NonNull String storagePath, @NonNull String downloadUrl,
            @NonNull String category, @Nullable String linkedEntityType, @Nullable String linkedEntityId,
            @NonNull String uploadedBy, long uploadedAt
    ) {
        this.documentId = documentId;
        this.homeId = homeId;
        this.fileName = fileName;
        this.fileType = fileType;
        this.storagePath = storagePath;
        this.downloadUrl = downloadUrl;
        this.category = category;
        this.linkedEntityType = linkedEntityType;
        this.linkedEntityId = linkedEntityId;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
    }

    public HomeDocument toDomain() {
        return new HomeDocument(documentId, homeId, fileName, fileType, storagePath, downloadUrl,
                category, linkedEntityType, linkedEntityId, uploadedBy, uploadedAt);
    }

    public static DocumentEntity fromDomain(HomeDocument d) {
        return new DocumentEntity(d.getDocumentId(), d.getHomeId(), d.getFileName(), d.getFileType(),
                d.getStoragePath(), d.getDownloadUrl(), d.getCategory(), d.getLinkedEntityType(),
                d.getLinkedEntityId(), d.getUploadedBy(), d.getUploadedAt());
    }
}
