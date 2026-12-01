package com.slateblua.sim;

import java.util.OptionalDouble;
import java.util.Random;

public class Simulation {

    public record Result(int time, boolean reached, Town town) {

    }

    public record Summary(
            Strategy strategy,
            OutcomeCondition condition,
            int runs,
            int successes,
            long totalSuccessTime
    ) {
        public double successRate() {
            return runs == 0 ? 0.0 : 100.0 * successes / runs;
        }

        public OptionalDouble averageTimeToSuccess() {
            return successes == 0
                    ? OptionalDouble.empty()
                    : OptionalDouble.of((double) totalSuccessTime / successes);
        }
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

    public Summary runBatch(
            Strategy strategy,
            OutcomeCondition condition,
            int runs,
            int maxTime
    ) {
        int successes = 0;
        long totalTime = 0;

        for (int run = 0; run < runs; run++) {
            Result result = run(strategy, condition, maxTime, run);
            if (result.reached()) {
                successes++;
                totalTime += result.time();
            }
        }

        return new Summary(strategy, condition, runs, successes, totalTime);
    }
}
