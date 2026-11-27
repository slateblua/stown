import java.util.Random;

public class Simulation {

    public record Result(int time, boolean reached, Town town) {

    }

    public Result run(
            Strategy strategy,
            OutcomeCondition condition,
            int maxTime,
            long seed
    ) {
        final Town town = new Town();
        final Random random = new Random(seed);

        if (condition.isMet(town)) {
            return new Result(0, true, town);
        }

        for (int time = 1; time <= maxTime; time++) {
            Action action = strategy.choose(town);
            town.apply(strategy, action, random);

            if (condition.isMet(town)) {
                return new Result(time, true, town);
            }
        }

        return new Result(maxTime, false, town);
    }
}