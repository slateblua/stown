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
                if (town.getTrust() <= town.getWealth()
                        && town.getTrust() <= town.getJustice()) {
                    return Action.ENFORCE_HONESTY;
                }

                if (town.getWealth() <= town.getJustice()) {
                    return Action.ENCOURAGE_TRADE;
                }

                return Action.ENFORCE_FAIRNESS;
            }
        };
    }
}