package com.slateblua.sim;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Random;

public class Simulation {

    public record Result(int time, boolean reached, Town town) {

    }

    public record Summary(
            Strategy strategy,
            OutcomeCondition condition,
            int runs,
            int maxTime,
            int successes,
            long totalSuccessTime,
            OptionalInt minSuccessTime,
            OptionalInt maxSuccessTime,
            double avgProduction,
            double avgLegal,
            double avgTrust,
            double avgStability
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
        int minTime = Integer.MAX_VALUE;
        int maxSuccessTime = Integer.MIN_VALUE;
        double sumProduction = 0.0;
        double sumLegal = 0.0;
        double sumTrust = 0.0;
        double sumStability = 0.0;

        for (int run = 0; run < runs; run++) {
            Result result = run(strategy, condition, maxTime, run);
            Town town = result.town();
            sumProduction += town.getProduction();
            sumLegal += town.getLegal();
            sumTrust += town.getTrust();
            sumStability += town.getStability();

            if (result.reached()) {
                successes++;
                int time = result.time();
                totalTime += time;
                if (time < minTime) {
                    minTime = time;
                }
                if (time > maxSuccessTime) {
                    maxSuccessTime = time;
                }
            }
        }

        double divisor = runs == 0 ? 1.0 : runs;
        return new Summary(
                strategy,
                condition,
                runs,
                maxTime,
                successes,
                totalTime,
                successes == 0 ? OptionalInt.empty() : OptionalInt.of(minTime),
                successes == 0 ? OptionalInt.empty() : OptionalInt.of(maxSuccessTime),
                runs == 0 ? 0.0 : sumProduction / divisor,
                runs == 0 ? 0.0 : sumLegal / divisor,
                runs == 0 ? 0.0 : sumTrust / divisor,
                runs == 0 ? 0.0 : sumStability / divisor
        );
    }
}
