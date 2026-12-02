package com.slateblua.sim;

import java.util.Arrays;

/**
 * Pure domain state of a town across the four sectors in [0.0, 1.0].
 * Simulation dynamics and stochastic shocks are handled by {@link Simulation}.
 */
public class Town {
    private final double[] sectors = new double[Sector.COUNT];

    public Town() {
        Arrays.fill(sectors, 0.50);
    }

    public Town(double production, double legal, double trust, double stability) {
        sectors[Sector.PRODUCTION.index()] = clamp(production);
        sectors[Sector.LEGAL.index()] = clamp(legal);
        sectors[Sector.TRUST.index()] = clamp(trust);
        sectors[Sector.STABILITY.index()] = clamp(stability);
    }

    public Town(double[] initialSectors) {
        if (initialSectors.length != Sector.COUNT) {
            throw new IllegalArgumentException("Expected " + Sector.COUNT + " sectors");
        }
        for (int i = 0; i < Sector.COUNT; i++) {
            sectors[i] = clamp(initialSectors[i]);
        }
    }

    public Town copy() {
        return new Town(sectors);
    }

    public double get(Sector sector) {
        return sectors[sector.index()];
    }

    public void setState(double[] nextState) {
        for (int i = 0; i < Sector.COUNT; i++) {
            sectors[i] = clamp(nextState[i]);
        }
    }

    public void applyDelta(double[] deltas) {
        for (int i = 0; i < Sector.COUNT; i++) {
            sectors[i] = clamp(sectors[i] + deltas[i]);
        }
    }

    public double[] toStateArray() {
        return Arrays.copyOf(sectors, Sector.COUNT);
    }

    public double getProduction() {
        return sectors[Sector.PRODUCTION.index()];
    }

    public double getLegal() {
        return sectors[Sector.LEGAL.index()];
    }

    public double getTrust() {
        return sectors[Sector.TRUST.index()];
    }

    public double getStability() {
        return sectors[Sector.STABILITY.index()];
    }

    public double minSector() {
        double min = Double.POSITIVE_INFINITY;
        for (double v : sectors) {
            if (v < min) min = v;
        }
        return min;
    }

    private static double clamp(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }

    @Override
    public String toString() {
        return "Production=%.2f, Legal=%.2f, Trust=%.2f, Stability=%.2f"
                .formatted(getProduction(), getLegal(), getTrust(), getStability());
    }
}
