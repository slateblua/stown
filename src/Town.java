import java.util.Random;

public class Town {
    private int trust = 50;
    private int wealth = 50;
    private int justice = 50;
    private int stability = 50;

    public void apply(Action action, Random random) {
        switch (action) {
            case ENFORCE_HONESTY -> {
                trust += 8;
                wealth -= 3;
                justice += 5;
                stability += 1;
            }
            case ENCOURAGE_TRADE -> {
                trust += 1;
                wealth += 8;
                stability += 2;
            }
            case ENFORCE_FAIRNESS -> {
                trust += 2;
                wealth -= 2;
                justice += 8;
                stability += 1;
            }
        }

        // Feedback effects.
        wealth += Math.round((trust - 50) * 0.04f);
        stability += Math.round(
                (trust + justice - 100) * 0.03f
        );

        // Random event: 20% probability per time unit.
        if (random.nextDouble() < 0.20) {
            int change = random.nextBoolean() ? 5 : -5;

            switch (random.nextInt(4)) {
                case 0 -> trust += change;
                case 1 -> wealth += change;
                case 2 -> justice += change;
                case 3 -> stability += change;
            }
        }

        trust = clamp(trust);
        wealth = clamp(wealth);
        justice = clamp(justice);
        stability = clamp(stability);
    }

    public int getTrust() {
        return trust;
    }

    public int getWealth() {
        return wealth;
    }

    public int getJustice() {
        return justice;
    }

    public int getStability() {
        return stability;
    }

    public int score() {
        return (trust + wealth + justice + stability) / 4;
    }

    public boolean isThriving() {
        return trust >= 40
                && wealth >= 40
                && justice >= 40
                && stability >= 40;
    }

    private int clamp(int value) {
        return Math.clamp(value, 0, 100);
    }

    @Override
    public String toString() {
        return "Trust=%d, Wealth=%d, Justice=%d, Stability=%d"
                .formatted(trust, wealth, justice, stability);
    }
}