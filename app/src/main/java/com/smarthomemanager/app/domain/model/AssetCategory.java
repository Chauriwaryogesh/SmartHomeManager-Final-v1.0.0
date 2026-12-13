package com.smarthomemanager.app.domain.model;

public enum AssetCategory {
    ELECTRONICS("Electronics"),
    FURNITURE("Furniture"),
    KITCHEN_APPLIANCES("Kitchen Appliances"),
    ELECTRICAL_EQUIPMENT("Electrical Equipment"),
    PLUMBING_EQUIPMENT("Plumbing Equipment"),
    BATHROOM_EQUIPMENT("Bathroom Equipment"),
    SECURITY_EQUIPMENT("Security Equipment"),
    HOME_DECOR("Home Decor"),
    GARDEN_EQUIPMENT("Garden Equipment"),
    TOOLS("Tools"),
    OTHER("Other");

    private final String label;
    AssetCategory(String label) { this.label = label; }
    public String getLabel() { return label; }
    public static AssetCategory fromString(String s) {
        if (s == null) return OTHER;
        try { return valueOf(s); } catch (IllegalArgumentException e) { return OTHER; }
    }
}
