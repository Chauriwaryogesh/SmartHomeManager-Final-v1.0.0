package com.smarthomemanager.app.domain.calculator;

import com.smarthomemanager.app.domain.model.HomeExpense;
import com.smarthomemanager.app.domain.model.MaintenanceRecord;
import com.smarthomemanager.app.domain.model.RepairRecord;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Computes household financial totals while preventing double-counting
 * when expenses are linked to Maintenance or Repair records.
 */
public final class ExpenseAggregator {

    private ExpenseAggregator() {
    }

    public static long computeDeduplicatedTotalPaise(
            List<HomeExpense> expenses,
            List<MaintenanceRecord> maintenances,
            List<RepairRecord> repairs
    ) {
        long total = 0L;
        Set<String> accountedMaintIds = new HashSet<>();
        Set<String> accountedRepairIds = new HashSet<>();

        if (expenses != null) {
            for (HomeExpense e : expenses) {
                total += Math.max(0L, e.getAmountPaise());
                if (e.getMaintenanceId() != null && !e.getMaintenanceId().isEmpty()) {
                    accountedMaintIds.add(e.getMaintenanceId());
                }
                if (e.getRepairId() != null && !e.getRepairId().isEmpty()) {
                    accountedRepairIds.add(e.getRepairId());
                }
            }
        }
        if (maintenances != null) {
            for (MaintenanceRecord m : maintenances) {
                if ("COMPLETED".equalsIgnoreCase(m.getStatus())
                        && !accountedMaintIds.contains(m.getMaintenanceId())) {
                    total += Math.max(0L, m.getActualCostPaise());
                }
            }
        }
        if (repairs != null) {
            for (RepairRecord r : repairs) {
                if ("COMPLETED".equalsIgnoreCase(r.getStatus())
                        && !accountedRepairIds.contains(r.getRepairId())) {
                    total += Math.max(0L, r.getTotalCostPaise());
                }
            }
        }
        return total;
    }

    public static Map<String, Long> totalsByCategoryPaise(List<HomeExpense> expenses) {
        Map<String, Long> map = new HashMap<>();
        if (expenses == null) return map;
        for (HomeExpense e : expenses) {
            Long prev = map.get(e.getCategory());
            map.put(e.getCategory(), (prev == null ? 0L : prev) + Math.max(0L, e.getAmountPaise()));
        }
        return map;
    }
}
