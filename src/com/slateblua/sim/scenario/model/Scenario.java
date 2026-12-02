package com.slateblua.sim.scenario.model;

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
}
