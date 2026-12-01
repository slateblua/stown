package com.slateblua.sim;

public final class Strategies {
    private Strategies() {}

    public static Strategy economic() {
        return new Strategy() {
            @Override
            public String name() {
                return "Economic";
            }

            @Override
            public Action choose(Town town) {
                return Action.ENCOURAGE_TRADE;
            }

            @Override
            public void adjustCoefficients(Town town, Action action, LotkaVolterraSystem system) {
                system.modifyGrowthRate(Sector.PRODUCTION.index(), 0.18);
                system.modifyGrowthRate(Sector.LEGAL.index(), -0.02);
                system.modifyInteraction(Sector.PRODUCTION.index(), Sector.TRUST.index(), 0.08);
                system.modifyInteraction(Sector.PRODUCTION.index(), Sector.STABILITY.index(), 0.08);

                action.applyEffect(system);
            }
        };
    }

    public static Strategy justiceFirst() {
        return new Strategy() {
            @Override
            public String name() {
                return "Justice-first";
            }

            @Override
            public Action choose(Town town) {
                return Action.ENFORCE_FAIRNESS;
            }

            @Override
            public void adjustCoefficients(Town town, Action action, LotkaVolterraSystem system) {
                system.modifyGrowthRate(Sector.LEGAL.index(), 0.18);
                system.modifyGrowthRate(Sector.PRODUCTION.index(), -0.08);
                system.modifyInteraction(Sector.TRUST.index(), Sector.LEGAL.index(), 0.12);
                system.modifyInteraction(Sector.STABILITY.index(), Sector.LEGAL.index(), 0.12);
                system.modifyInteraction(Sector.PRODUCTION.index(), Sector.LEGAL.index(), -0.08);

                action.applyEffect(system);
            }
        };
    }

    public static Strategy balanced() {
        return new Strategy() {
            @Override
            public String name() {
                return "Balanced";
            }

            @Override
            public Action choose(Town town) {
                if (town.getTrust() <= town.getProduction()
                        && town.getTrust() <= town.getLegal()) {
                    return Action.ENFORCE_HONESTY;
                }

                if (town.getProduction() <= town.getLegal()) {
                    return Action.ENCOURAGE_TRADE;
                }

                return Action.ENFORCE_FAIRNESS;
            }

            @Override
            public void adjustCoefficients(Town town, Action action, LotkaVolterraSystem system) {
                // Balanced focus: support systemic equilibrium across all factions
                system.modifyGrowthRate(Sector.PRODUCTION.index(), 0.05);
                system.modifyGrowthRate(Sector.LEGAL.index(), 0.05);
                system.modifyGrowthRate(Sector.TRUST.index(), 0.05);
                system.modifyGrowthRate(Sector.STABILITY.index(), 0.05);

                action.applyEffect(system);
            }
        };
    }
}
