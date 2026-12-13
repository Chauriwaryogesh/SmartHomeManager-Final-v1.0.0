package com.smarthomemanager.app.domain.model;

public class TariffSlab {
    public final double fromUnits;
    public final double toUnits; // Double.MAX_VALUE for open-ended top slab
    public final long ratePerUnitPaise;

    public TariffSlab(double fromUnits, double toUnits, long ratePerUnitPaise) {
        this.fromUnits = fromUnits;
        this.toUnits = toUnits;
        this.ratePerUnitPaise = ratePerUnitPaise;
    }
}
