package com.slateblua.sim;

import com.slateblua.sim.scenario.model.Scenario;

import java.util.Random;

/**
 * Continuous-time Poisson shock model with state-dependent hazard rate
 * and correlated multi-sector shock profiles.
 */
public class ShockModel {
    private final double baseRate;
    private final double fragilitySensitivity;
    private final double shockScale;

    public ShockModel(Scenario scenario) {
        this.baseRate = scenario.baseShockRate();
        this.fragilitySensitivity = scenario.fragilitySensitivity();
        this.shockScale = scenario.shockScale();
    }

    /**
     * Instantaneous shock hazard rate lambda(x).
     * Lower stability increases shock frequency.
     */
    public double hazardRate(Town town) {
        double fragility = 1.0 - town.getStability();
        return Math.max(0.0, baseRate * (1.0 + fragilitySensitivity * fragility));
    }

    /**
     * Samples the next inter-arrival time from Exp(lambda(x)).
     */
    public double sampleNextInterArrival(Town town, Random random) {
        double rate = hazardRate(town);
        if (rate <= 0.0) {
            return Double.POSITIVE_INFINITY;
        }
        double u = Math.max(1e-12, random.nextDouble());
        return -Math.log(u) / rate;
    }

    /**
     * Applies a correlated multi-sector shock whose type probabilities depend on current town health.
     */
    public void applyCorrelatedShock(Town town, Random random) {
        double instability = 1.0 - town.getStability();
        double lowTrust = 1.0 - town.getTrust();
        double regulatoryGap = Math.max(0.0, town.getProduction() - town.getLegal());

        double wBust = 0.85;
        double wBoom = 0.85 + 0.6 * town.getTrust();
        double wScandal = 0.55 + 2.2 * regulatoryGap;
        double wUnrest = 0.45 + 1.8 * instability + lowTrust;
        double wRenewal = 0.65 + 1.3 * (town.getLegal() * town.getTrust());

        double total = wBust + wBoom + wScandal + wUnrest + wRenewal;
        double roll = random.nextDouble() * total;

        double[] baseProfile;
        if ((roll -= wBust) < 0) {
            baseProfile = new double[]{-0.05, 0.00, -0.02, -0.01};
        } else if ((roll -= wBoom) < 0) {
            baseProfile = new double[]{0.05, 0.00, 0.02, 0.01};
        } else if ((roll -= wScandal) < 0) {
            baseProfile = new double[]{-0.01, -0.05, -0.04, -0.02};
        } else if (roll - wUnrest < 0) {
            baseProfile = new double[]{-0.03, -0.02, -0.04, -0.05};
        } else {
            baseProfile = new double[]{0.02, 0.03, 0.04, 0.04};
        }

        double severity = shockScale * (0.85 + 0.30 * instability);
        double[] scaled = new double[Sector.COUNT];
        for (int i = 0; i < Sector.COUNT; i++) {
            scaled[i] = baseProfile[i] * severity;
        }
        town.applyDelta(scaled);
    }
}
