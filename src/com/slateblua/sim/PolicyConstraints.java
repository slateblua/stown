package com.slateblua.sim;

/**
 * Models real-world governance friction:
 * 1. Institutional capacity scaling (low trust/stability reduces policy effectiveness).
 * 2. Policy switching lag (changing actions incurs temporary implementation friction).
 */
public record PolicyConstraints(
        double minCapacityFloor,
        double switchEfficiencyMultiplier
) {
    public static PolicyConstraints standard() {
        return new PolicyConstraints(0.45, 0.75);
    }

    public double effectiveness(Town town, Action current, Action previous) {
        double institutionalBasis = switch (current) {
            case ENCOURAGE_TRADE -> 0.5 * (town.getLegal() + town.getStability());
            case ENFORCE_FAIRNESS, ENFORCE_HONESTY -> 0.5 * (town.getTrust() + town.getStability());
            case STABILIZE_INSTITUTIONS -> 0.5 * (town.getLegal() + town.getTrust());
        };

        double capacityFactor = minCapacityFloor + (1.0 - minCapacityFloor) * institutionalBasis;
        double switchFactor = (previous != null && previous != current)
                ? switchEfficiencyMultiplier
                : 1.0;

        return capacityFactor * switchFactor;
    }
}
