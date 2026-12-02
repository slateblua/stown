package com.slateblua.sim;

/**
 * Town archetype presets combining initial sector levels with shock regime parameters.
 */
public record Scenario(
        String name,
        double[] initialSectors,
        double baseShockRate,
        double fragilitySensitivity,
        double shockScale
) {
    public Town createInitialTown() {
        return new Town(initialSectors);
    }

    public static Scenario baseline() {
        return new Scenario(
                "Baseline",
                new double[]{0.50, 0.50, 0.50, 0.50},
                0.20,
                1.20,
                1.00
        );
    }

    public static Scenario postCrisis() {
        return new Scenario(
                "Post-Crisis",
                new double[]{0.30, 0.35, 0.25, 0.25},
                0.30,
                1.50,
                1.10
        );
    }

    public static Scenario boomingFragile() {
        return new Scenario(
                "Booming & Fragile",
                new double[]{0.75, 0.30, 0.35, 0.30},
                0.25,
                1.80,
                1.15
        );
    }

    public static Scenario overRegulated() {
        return new Scenario(
                "Over-Regulated",
                new double[]{0.25, 0.75, 0.55, 0.60},
                0.15,
                1.00,
                0.90
        );
    }
}
