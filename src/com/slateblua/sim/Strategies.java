package com.slateblua.sim;

public final class Strategies {
    private Strategies() {}

    public static Strategy economic = new Strategy() {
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
