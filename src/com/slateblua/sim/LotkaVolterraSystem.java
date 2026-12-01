package com.slateblua.sim;

import java.util.Arrays;

public class LotkaVolterraSystem {
    public static final int SIZE = 4;

    private final double[] r;       // Intrinsic growth rates vector
    private final double[][] a;     // Community interaction matrix (a[i][j])

    public LotkaVolterraSystem(double[] r, double[][] a) {
        this.r = Arrays.copyOf(r, SIZE);
        this.a = new double[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            this.a[i] = Arrays.copyOf(a[i], SIZE);
        }
    }

    public static LotkaVolterraSystem createDefault() {
        double[] rBase = {0.02, 0.01, 0.01, 0.01};
        double[][] aBase = {
                // Prod,   Legal,  Trust,  Stab
                {-0.25,   -0.05,   0.12,   0.12}, // Production
                { 0.08,   -0.22,   0.05,   0.05}, // Legal
                {-0.04,    0.15,  -0.22,   0.08}, // Trust
                { 0.05,    0.12,   0.12,  -0.25}  // Stability
        };
        return new LotkaVolterraSystem(rBase, aBase);
    }

    public LotkaVolterraSystem copy() {
        return new LotkaVolterraSystem(this.r, this.a);
    }

    public void modifyGrowthRate(int i, double delta) {
        r[i] += delta;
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

    public double[] stepRK4(double[] x, double dt) {
        double[] k1 = computeDerivatives(x);

        double[] xTemp1 = new double[SIZE];
        for (int i = 0; i < SIZE; i++) {
            xTemp1[i] = x[i] + 0.5 * dt * k1[i];
        }
        double[] k2 = computeDerivatives(xTemp1);

        double[] xTemp2 = new double[SIZE];
        for (int i = 0; i < SIZE; i++) {
            xTemp2[i] = x[i] + 0.5 * dt * k2[i];
        }
        double[] k3 = computeDerivatives(xTemp2);

        double[] xTemp3 = new double[SIZE];
        for (int i = 0; i < SIZE; i++) {
            xTemp3[i] = x[i] + dt * k3[i];
        }
        double[] k4 = computeDerivatives(xTemp3);

        double[] xNext = new double[SIZE];
        for (int i = 0; i < SIZE; i++) {
            xNext[i] = x[i] + (dt / 6.0) * (k1[i] + 2.0 * k2[i] + 2.0 * k3[i] + k4[i]);
            xNext[i] = Math.clamp(xNext[i], 0.0, 1.0);
        }
        return xNext;
    }
}
