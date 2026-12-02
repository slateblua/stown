package com.slateblua.sim;

public enum Action {
    ENFORCE_HONESTY,
    ENCOURAGE_TRADE,
    ENFORCE_FAIRNESS,
    STABILIZE_INSTITUTIONS;

    public void applyEffect(LotkaVolterraSystem system) {
        applyEffect(system, 1.0);
    }

    public void applyEffect(LotkaVolterraSystem system, double effectiveness) {
        double eff = Math.clamp(effectiveness, 0.0, 1.5);
        switch (this) {
            case ENCOURAGE_TRADE -> {
                system.modifyGrowthRate(Sector.PRODUCTION, 0.10 * eff);
                system.modifyGrowthRate(Sector.STABILITY, 0.02 * eff);
                system.modifyGrowthRate(Sector.LEGAL, -0.02);
            }
            case ENFORCE_FAIRNESS -> {
                system.modifyGrowthRate(Sector.LEGAL, 0.10 * eff);
                system.modifyGrowthRate(Sector.TRUST, 0.03 * eff);
                system.modifyGrowthRate(Sector.PRODUCTION, -0.03);
            }
            case ENFORCE_HONESTY -> {
                system.modifyGrowthRate(Sector.TRUST, 0.10 * eff);
                system.modifyGrowthRate(Sector.LEGAL, 0.03 * eff);
                system.modifyGrowthRate(Sector.PRODUCTION, -0.02);
            }
            case STABILIZE_INSTITUTIONS -> {
                system.modifyGrowthRate(Sector.STABILITY, 0.10 * eff);
                system.modifyGrowthRate(Sector.TRUST, 0.02 * eff);
                system.modifyGrowthRate(Sector.PRODUCTION, -0.02);
            }
        }
    }
}
