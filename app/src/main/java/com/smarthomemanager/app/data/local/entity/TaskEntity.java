package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.HouseholdTask;
import com.smarthomemanager.app.domain.model.RecurrenceFrequency;

@Entity(tableName = "household_tasks")
public class TaskEntity {
    @PrimaryKey @NonNull public String taskId;
    @NonNull public String seriesId;
    @NonNull public String homeId;
    @NonNull public String title;
    @Nullable public String description;
    @NonNull public String category;
    @NonNull public String priority;
    @Nullable public String assignedTo;
    public long startDate;
    public long dueDate;
    @Nullable public String dueTime;
    @NonNull public String recurrence;
    @NonNull public String status;
    public long completionDate;
    @Nullable public String completionNotes;
    @NonNull public String createdBy;
    public long createdAt;

    public TaskEntity(
            @NonNull String taskId, @NonNull String seriesId, @NonNull String homeId,
            @NonNull String title, @Nullable String description, @NonNull String category,
            @NonNull String priority, @Nullable String assignedTo, long startDate, long dueDate,
            @Nullable String dueTime, @NonNull String recurrence, @NonNull String status,
            long completionDate, @Nullable String completionNotes, @NonNull String createdBy,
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

    public HouseholdTask toDomain() {
        return new HouseholdTask(taskId, seriesId, homeId, title, description, category, priority,
                assignedTo, startDate, dueDate, dueTime, RecurrenceFrequency.fromString(recurrence),
                status, completionDate, completionNotes, createdBy, createdAt);
    }

    public static TaskEntity fromDomain(HouseholdTask t) {
        return new TaskEntity(t.getTaskId(), t.getSeriesId(), t.getHomeId(), t.getTitle(),
                t.getDescription(), t.getCategory(), t.getPriority(), t.getAssignedTo(), t.getStartDate(),
                t.getDueDate(), t.getDueTime(), t.getRecurrence().name(), t.getStatus(),
                t.getCompletionDate(), t.getCompletionNotes(), t.getCreatedBy(), t.getCreatedAt());
    }
}
