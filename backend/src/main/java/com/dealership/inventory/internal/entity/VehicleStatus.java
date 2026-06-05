package com.dealership.inventory.internal.entity;

import java.util.Map;
import java.util.Set;

/**
 * Inventory lifecycle of a vehicle. A dealership's stock isn't a flat list —
 * it moves through states, and illegal jumps (selling a sold vehicle) are
 * rejected with a conflict.
 */
public enum VehicleStatus {

    AVAILABLE,
    RESERVED,
    SOLD;

    private static final Map<VehicleStatus, Set<VehicleStatus>> ALLOWED_TRANSITIONS = Map.of(
            AVAILABLE, Set.of(RESERVED, SOLD),
            RESERVED, Set.of(AVAILABLE, SOLD),
            SOLD, Set.of());

    public boolean canTransitionTo(VehicleStatus target) {
        return ALLOWED_TRANSITIONS.get(this).contains(target);
    }
}
