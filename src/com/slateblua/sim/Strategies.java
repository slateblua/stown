package com.slateblua.sim;

import java.util.List;

public final class Strategies {
    private static final double HYSTERESIS_MARGIN = 0.04;

    private Strategies() {}

    public static List<Strategy> all() {
        return List.of(economic(), justiceFirst(), balanced());
    }

    public static Strategy economic() {
        return new Strategy() {
            @Override
            public String name() {
                return "Economic";
            }

            @Override
            public Action choose(Town town, Action previousAction) {
                return Action.ENCOURAGE_TRADE;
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
            public Action choose(Town town, Action previousAction) {
                return Action.ENFORCE_FAIRNESS;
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
            public Action choose(Town town, Action previousAction) {
                Sector weakest = findWeakestSector(town);
                Action targetAction = actionFor(weakest);

                if (previousAction == null || previousAction == targetAction) {
                    return targetAction;
                }

                Sector currentSector = sectorFor(previousAction);
                if (town.get(currentSector) - town.get(weakest) < HYSTERESIS_MARGIN) {
                    return previousAction;
                }
                return targetAction;
            }

            private Sector findWeakestSector(Town town) {
                Sector weakest = Sector.PRODUCTION;
                for (Sector sector : Sector.values()) {
                    if (town.get(sector) < town.get(weakest)) {
                        weakest = sector;
                    }
                }
                return weakest;
            }

            private Action actionFor(Sector sector) {
                return switch (sector) {
                    case PRODUCTION -> Action.ENCOURAGE_TRADE;
                    case LEGAL -> Action.ENFORCE_FAIRNESS;
                    case TRUST -> Action.ENFORCE_HONESTY;
                    case STABILITY -> Action.STABILIZE_INSTITUTIONS;
                };
            }

            private Sector sectorFor(Action action) {
                return switch (action) {
                    case ENCOURAGE_TRADE -> Sector.PRODUCTION;
                    case ENFORCE_FAIRNESS -> Sector.LEGAL;
                    case ENFORCE_HONESTY -> Sector.TRUST;
                    case STABILIZE_INSTITUTIONS -> Sector.STABILITY;
                };
            }
        };
    }
}
