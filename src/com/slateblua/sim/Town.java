package com.slateblua.sim;

import java.util.Random;

public class Town {
    private double production = 0.50;
    private double legal = 0.50;
    private double trust = 0.50;
    private double stability = 0.50;

    private final LotkaVolterraSystem baseSystem = LotkaVolterraSystem.createDefault();

    public Town() { }

    public Town(double production, double legal, double trust, double stability) {
        this.production = clamp(production);
        this.legal = clamp(legal);
        this.trust = clamp(trust);
        this.stability = clamp(stability);
    }

    public void apply(Strategy strategy, Action action, Random random) {
        LotkaVolterraSystem stepSystem = baseSystem.copy();

        if (strategy != null) {
            strategy.adjustCoefficients(this, action, stepSystem);
        } else if (action != null) {
            action.applyEffect(stepSystem);
        }

        double[] state = toStateArray();

        double[] nextState = stepSystem.stepRK4(state, 1.0);

        // Stochastic environmental perturbation: 20% probability per time unit
        if (random.nextDouble() < 0.20) {
            double change = random.nextBoolean() ? 0.05 : -0.05;
            int factionIndex = random.nextInt(LotkaVolterraSystem.SIZE);
            nextState[factionIndex] = clamp(nextState[factionIndex] + change);
        }

        this.production = clamp(nextState[Sector.PRODUCTION.index()]);
        this.legal = clamp(nextState[Sector.LEGAL.index()]);
        this.trust = clamp(nextState[Sector.TRUST.index()]);
        this.stability = clamp(nextState[Sector.STABILITY.index()]);
    }

    public double[] toStateArray() {
        return new double[]{production, legal, trust, stability};
    }

    public double getProduction() {
        return production;
    }

    public double getLegal() {
        return legal;
    }

    public double getTrust() {
        return trust;
    }

    public double getStability() {
        return stability;
    }

    private double clamp(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }

    @Override
    public String toString() {
        return "Production=%.2f, Legal=%.2f, Trust=%.2f, Stability=%.2f"
                .formatted(production, legal, trust, stability);
    }
}
