package com.slateblua.sim;

import java.util.Arrays;

/**
 * 4-sector Lotka-Volterra dynamical system:
 * dx_i / dt = x_i * (r_i + sum_j a_ij * x_j)
 * Integrated with sub-stepped 4th-order Runge-Kutta (RK4) on [0, 1]^4.
 */
public class LotkaVolterraSystem {
    public static final int SIZE = Sector.COUNT;
    private static final double DEFAULT_MAX_SUBSTEP = 0.1;

    private final double[] r;
    private final double[][] a;

    public LotkaVolterraSystem(double[] r, double[][] a) {
        if (r.length != SIZE || a.length != SIZE) {
            throw new IllegalArgumentException("Expected dimension " + SIZE);
        }
        this.r = Arrays.copyOf(r, SIZE);
        this.a = new double[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            if (a[i].length != SIZE) {
                throw new IllegalArgumentException("Expected square matrix of size " + SIZE);
            }
            this.a[i] = Arrays.copyOf(a[i], SIZE);
        }
    }

    /**
     * Calibrated baseline system where self-damping dominates at x = 1.0
     * and an interior equilibrium exists near ~0.50 without policy intervention.
     */
    public static LotkaVolterraSystem createDefault() {
        double[] rBase = {0.06, 0.05, 0.05, 0.05};
        double[][] aBase = {
                // Prod,   Legal,  Trust,  Stab
                {-0.32,  -0.02,   0.10,   0.10}, // Production
                { 0.04,  -0.30,   0.08,   0.08}, // Legal
                {-0.03,   0.12,  -0.30,   0.10}, // Trust
                { 0.05,   0.08,   0.10,  -0.32}  // Stability
        };
        return new LotkaVolterraSystem(rBase, aBase);
    }

    public LotkaVolterraSystem copy() {
        return new LotkaVolterraSystem(this.r, this.a);
    }

    public void modifyGrowthRate(Sector sector, double delta) {
        r[sector.index()] += delta;
    }

    public void modifyGrowthRate(int i, double delta) {
        r[i] += delta;
    }

    public void modifyInteraction(Sector target, Sector source, double delta) {
        a[target.index()][source.index()] += delta;
    }

    public void modifyInteraction(int i, int j, double delta) {
        a[i][j] += delta;
    }

    public double[] computeDerivatives(double[] x) {
        double[] dx = new double[SIZE];
        for (int i = 0; i < SIZE; i++) {
            double interactionSum = 0.0;
            for (int j = 0; j < SIZE; j++) {
                interactionSum += a[i][j] * x[j];
            }
            dx[i] = x[i] * (r[i] + interactionSum);
        }
        return dx;
    }

    /**
     * Integrates the ODEs over {@code duration} using sub-steps of at most {@code DEFAULT_MAX_SUBSTEP}.
     */
    public double[] integrate(double[] state, double duration) {
        return integrate(state, duration, DEFAULT_MAX_SUBSTEP);
    }

    public double[] integrate(double[] state, double duration, double maxSubStep) {
        if (duration <= 0.0) {
            return clampAll(Arrays.copyOf(state, SIZE));
        }
        int steps = Math.max(1, (int) Math.ceil(duration / maxSubStep));
        double h = duration / steps;
        double[] current = clampAll(Arrays.copyOf(state, SIZE));
        for (int s = 0; s < steps; s++) {
            current = stepRK4(current, h);
        }
        return current;
    }

    public double[] stepRK4(double[] x, double dt) {
        double[] k1 = computeDerivatives(x);

        double[] xTemp = new double[SIZE];
        for (int i = 0; i < SIZE; i++) {
            xTemp[i] = clamp(x[i] + 0.5 * dt * k1[i]);
        }
        double[] k2 = computeDerivatives(xTemp);

        for (int i = 0; i < SIZE; i++) {
            xTemp[i] = clamp(x[i] + 0.5 * dt * k2[i]);
        }
        double[] k3 = computeDerivatives(xTemp);

        for (int i = 0; i < SIZE; i++) {
            xTemp[i] = clamp(x[i] + dt * k3[i]);
        }
        double[] k4 = computeDerivatives(xTemp);

        double[] xNext = new double[SIZE];
        for (int i = 0; i < SIZE; i++) {
            xNext[i] = clamp(x[i] + (dt / 6.0) * (k1[i] + 2.0 * k2[i] + 2.0 * k3[i] + k4[i]));
        }
        return xNext;
    }

    private static double[] clampAll(double[] values) {
        for (int i = 0; i < values.length; i++) {
            values[i] = clamp(values[i]);
        }
        return values;
    }

    private static double clamp(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }
}
