package com.smarthomemanager.app.presentation.operations;

public class OperationCardItem {
    public final String id;
    public final String title;
    public final String subtitle;
    public final String badge;
    public final String actionLabel;

    public OperationCardItem(String id, String title, String subtitle, String badge, String actionLabel) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.badge = badge;
        this.actionLabel = actionLabel;
    }
}
