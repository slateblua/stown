package com.slateblua.sim;

public enum Action {
    ENFORCE_HONESTY,
    ENCOURAGE_TRADE,
    ENFORCE_FAIRNESS;

    public void applyEffect(LotkaVolterraSystem system) {
        switch (this) {
            case ENCOURAGE_TRADE -> {
                system.modifyGrowthRate(Sector.PRODUCTION.index(), 0.12); // Boost production growth
                system.modifyGrowthRate(Sector.STABILITY.index(), 0.02);  // Economic activity bolsters stability
                system.modifyGrowthRate(Sector.TRUST.index(), 0.01);      // Commerce builds social ties
            }
            case ENFORCE_FAIRNESS -> {
                system.modifyGrowthRate(Sector.LEGAL.index(), 0.12);       // Strengthen legal framework
                system.modifyGrowthRate(Sector.TRUST.index(), 0.04);       // Fairness fosters trust
                system.modifyGrowthRate(Sector.PRODUCTION.index(), -0.03); // Regulatory compliance overhead
            }
            case ENFORCE_HONESTY -> {
                system.modifyGrowthRate(Sector.TRUST.index(), 0.12);       // Build civic trust directly
                system.modifyGrowthRate(Sector.LEGAL.index(), 0.04);       // Honest norms strengthen legal compliance
                system.modifyGrowthRate(Sector.PRODUCTION.index(), -0.02); // Oversight friction
            }
        }
    }
}
