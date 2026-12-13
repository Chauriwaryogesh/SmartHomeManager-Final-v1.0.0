package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class HouseholdTask {

    @NonNull private final String taskId;
    @NonNull private final String seriesId;
    @NonNull private final String homeId;
    @NonNull private final String title;
    @Nullable private final String description;
    @NonNull private final String category;
    @NonNull private final String priority; // LOW, MEDIUM, HIGH, URGENT
    @Nullable private final String assignedTo;
    private final long startDate;
    private final long dueDate;
    @Nullable private final String dueTime;
    @NonNull private final RecurrenceFrequency recurrence;
    @NonNull private final String status; // PENDING, IN_PROGRESS, COMPLETED, OVERDUE, CANCELLED
    private final long completionDate;
    @Nullable private final String completionNotes;
    @NonNull private final String createdBy;
    private final long createdAt;

    public HouseholdTask(
            @NonNull String taskId,
            @NonNull String seriesId,
            @NonNull String homeId,
            @NonNull String title,
            @Nullable String description,
            @NonNull String category,
            @NonNull String priority,
            @Nullable String assignedTo,
            long startDate,
            long dueDate,
            @Nullable String dueTime,
            @NonNull RecurrenceFrequency recurrence,
            @NonNull String status,
            long completionDate,
            @Nullable String completionNotes,
            @NonNull String createdBy,
            long createdAt
    ) {
        this.taskId = taskId;
        this.seriesId = seriesId;
        this.homeId = homeId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.assignedTo = assignedTo;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.recurrence = recurrence;
        this.status = status;
        this.completionDate = completionDate;
        this.completionNotes = completionNotes;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    @NonNull public String getTaskId() { return taskId; }
    @NonNull public String getSeriesId() { return seriesId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getTitle() { return title; }
    @Nullable public String getDescription() { return description; }
    @NonNull public String getCategory() { return category; }
    @NonNull public String getPriority() { return priority; }
    @Nullable public String getAssignedTo() { return assignedTo; }
    public long getStartDate() { return startDate; }
    public long getDueDate() { return dueDate; }
    @Nullable public String getDueTime() { return dueTime; }
    @NonNull public RecurrenceFrequency getRecurrence() { return recurrence; }
    @NonNull public String getStatus() { return status; }
    public long getCompletionDate() { return completionDate; }
    @Nullable public String getCompletionNotes() { return completionNotes; }
    @NonNull public String getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }

    public boolean isOverdue(long nowMillis) {
        return !"COMPLETED".equalsIgnoreCase(status)
                && !"CANCELLED".equalsIgnoreCase(status)
                && dueDate > 0
                && dueDate < nowMillis;
    }
}
