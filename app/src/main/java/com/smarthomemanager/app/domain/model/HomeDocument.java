package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class HomeDocument {

    public static final long MAX_FILE_SIZE_BYTES = 15L * 1024L * 1024L;

    @NonNull private final String documentId;
    @NonNull private final String homeId;
    @NonNull private final String fileName;
    @NonNull private final String fileType;
    @NonNull private final String storagePath;
    @NonNull private final String downloadUrl;
    @NonNull private final String category;
    @Nullable private final String linkedEntityType;
    @Nullable private final String linkedEntityId;
    @NonNull private final String uploadedBy;
    private final long uploadedAt;

    public HomeDocument(
            @NonNull String documentId,
            @NonNull String homeId,
            @NonNull String fileName,
            @NonNull String fileType,
            @NonNull String storagePath,
            @NonNull String downloadUrl,
            @NonNull String category,
            @Nullable String linkedEntityType,
            @Nullable String linkedEntityId,
            @NonNull String uploadedBy,
            long uploadedAt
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

    @NonNull public String getDocumentId() { return documentId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getFileName() { return fileName; }
    @NonNull public String getFileType() { return fileType; }
    @NonNull public String getStoragePath() { return storagePath; }
    @NonNull public String getDownloadUrl() { return downloadUrl; }
    @NonNull public String getCategory() { return category; }
    @Nullable public String getLinkedEntityType() { return linkedEntityType; }
    @Nullable public String getLinkedEntityId() { return linkedEntityId; }
    @NonNull public String getUploadedBy() { return uploadedBy; }
    public long getUploadedAt() { return uploadedAt; }

    public static boolean isAllowedMimeType(String mimeType) {
        if (mimeType == null) return false;
        return "application/pdf".equals(mimeType)
                || "image/jpeg".equals(mimeType)
                || "image/png".equals(mimeType)
                || "image/webp".equals(mimeType);
    }
}
