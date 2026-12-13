package com.smarthomemanager.app.domain.calculator;

import com.smarthomemanager.app.domain.model.RepairRecord;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RepairAnalyticsCalculator {

    private RepairAnalyticsCalculator() {
    }

    public static long calculateTotalRepairCost(long labourPaise, long partsPaise, long additionalPaise) {
        return Math.max(0L, labourPaise) + Math.max(0L, partsPaise) + Math.max(0L, additionalPaise);
    }

    public static Map<String, Long> totalCostPerAppliance(List<RepairRecord> repairs) {
        Map<String, Long> map = new HashMap<>();
        if (repairs == null) return map;
        for (RepairRecord r : repairs) {
            if ("CANCELLED".equalsIgnoreCase(r.getStatus())) continue;
            String key = r.getApplianceId() != null && !r.getApplianceId().isEmpty()
                    ? r.getApplianceId()
                    : (r.getAssetId() != null ? r.getAssetId() : "GENERAL");
            Long prev = map.get(key);
            map.put(key, (prev == null ? 0L : prev) + r.getTotalCostPaise());
        }
        return map;
    }

    public static Map<String, Integer> detectRepeatedFailures(List<RepairRecord> repairs, int threshold) {
        Map<String, Integer> counts = new HashMap<>();
        if (repairs == null) return counts;
        for (RepairRecord r : repairs) {
            if ("CANCELLED".equalsIgnoreCase(r.getStatus())) continue;
            String key = r.getApplianceId() != null && !r.getApplianceId().isEmpty()
                    ? r.getApplianceId()
                    : r.getAssetId();
            if (key == null || key.isEmpty()) continue;
            Integer prev = counts.get(key);
            counts.put(key, (prev == null ? 0 : prev) + 1);
        }
        Map<String, Integer> repeated = new HashMap<>();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() >= threshold) {
                repeated.put(e.getKey(), e.getValue());
            }
        }
        return repeated;
    }
}
