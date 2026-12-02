package com.slateblua.sim;

import com.slateblua.sim.scenario.model.Scenario;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Random;

/**
 * Hybrid continuous-time ODE + Poisson shock simulation engine.
 * Governance decisions occur on unit time ticks; shocks arrive with
 * state-dependent exponential inter-arrival times between ticks.
 */
public class Simulation {
    private static final double COLLAPSE_THRESHOLD = 0.15;

    private final LotkaVolterraSystem baseSystem;
    private final PolicyConstraints constraints;

    public Simulation() {
        this(LotkaVolterraSystem.createDefault(), PolicyConstraints.standard());
    }

    public Simulation(LotkaVolterraSystem baseSystem, PolicyConstraints constraints) {
        this.baseSystem = baseSystem.copy();
        this.constraints = constraints;
    }

    public record Result(
            int timeToReach,
            boolean reached,
            boolean sustainedAtEnd,
            boolean everCollapsed,
            int shockCount,
            int policySwitches,
            double healthyTimeFraction,
            Town finalTown
    ) {}

    public record Summary(
            Scenario scenario,
            Strategy strategy,
            OutcomeCondition condition,
            int runs,
            int maxTime,
            int successes,
            int sustained,
            int collapsed,
            long totalSuccessTime,
            double sumSuccessTimeSq,
            double sumHealthyFraction,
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

        public double sustainedRate() {
            return runs == 0 ? 0.0 : 100.0 * sustained / runs;
        }

        public double collapseRate() {
            return runs == 0 ? 0.0 : 100.0 * collapsed / runs;
        }

        public double healthyRate() {
            return runs == 0 ? 0.0 : 100.0 * sumHealthyFraction / runs;
        }

        public OptionalDouble averageTimeToSuccess() {
            return successes == 0
                    ? OptionalDouble.empty()
                    : OptionalDouble.of((double) totalSuccessTime / successes);
        }

        public OptionalDouble stdDevTimeToSuccess() {
            if (successes == 0) {
                return OptionalDouble.empty();
            }
            double mean = (double) totalSuccessTime / successes;
            double variance = Math.max(0.0, (sumSuccessTimeSq / successes) - mean * mean);
            return OptionalDouble.of(Math.sqrt(variance));
        }
    }

    public Result run(
            Scenario scenario,
            Strategy strategy,
            OutcomeCondition condition,
            int maxTime,
            long seed
    ) {
        final Town town = new Town(scenario.initialSectors());
        final ShockModel shockModel = new ShockModel(scenario);
        final Random random = new Random();

        boolean reached = condition.isMet(town);
        int timeToReach = reached ? 0 : maxTime;
        int healthySteps = reached ? 1 : 0;
        boolean everCollapsed = town.minSector() < COLLAPSE_THRESHOLD;

        Action previousAction = null;
        int shockCount = 0;
        int policySwitches = 0;
        double timeToNextShock = shockModel.sampleNextInterArrival(town, random);

        for (int step = 1; step <= maxTime; step++) {
            Action action = strategy.choose(town, previousAction);
            if (previousAction != null && action != previousAction) {
                policySwitches++;
            }

            double effectiveness = constraints.effectiveness(town, action, previousAction);
            LotkaVolterraSystem stepSystem = baseSystem.copy();
            strategy.adjustStructuralCoefficients(town, stepSystem);
            action.applyEffect(stepSystem, effectiveness);

            double remaining = 1.0;
            while (remaining > 1e-9) {
                if (timeToNextShock <= remaining) {
                    if (timeToNextShock > 1e-9) {
                        town.setState(stepSystem.integrate(town.toStateArray(), timeToNextShock));
                    }
                    shockModel.applyCorrelatedShock(town, random);
                    shockCount++;
                    if (town.minSector() < COLLAPSE_THRESHOLD) {
                        everCollapsed = true;
                    }
                    remaining -= timeToNextShock;
                    timeToNextShock = shockModel.sampleNextInterArrival(town, random);
                } else {
                    town.setState(stepSystem.integrate(town.toStateArray(), remaining));
                    timeToNextShock -= remaining;
                    remaining = 0.0;
                }
            }

            if (town.minSector() < COLLAPSE_THRESHOLD) {
                everCollapsed = true;
            }
            if (condition.isMet(town)) {
                healthySteps++;
                if (!reached) {
                    reached = true;
                    timeToReach = step;
                }
            }
            previousAction = action;
        }

        boolean sustainedAtEnd = condition.isMet(town);
        double healthyFraction = (double) healthySteps / (maxTime + 1);

        return new Result(
                timeToReach,
                reached,
                sustainedAtEnd,
                everCollapsed,
                shockCount,
                policySwitches,
                healthyFraction,
                town.copy()
        );
    }

    public Summary runBatch(
            Scenario scenario,
            Strategy strategy,
            OutcomeCondition condition,
            int runs,
            int maxTime
    ) {
        int successes = 0;
        int sustained = 0;
        int collapsed = 0;
        long totalTime = 0;
        double sumTimeSq = 0.0;
        double sumHealthy = 0.0;
        int minTime = Integer.MAX_VALUE;
        int maxSuccessTime = Integer.MIN_VALUE;
        double sumProduction = 0.0;
        double sumLegal = 0.0;
        double sumTrust = 0.0;
        double sumStability = 0.0;

        for (int run = 0; run < runs; run++) {
            Result result = run(scenario, strategy, condition, maxTime, run);
            Town town = result.finalTown();
            sumProduction += town.getProduction();
            sumLegal += town.getLegal();
            sumTrust += town.getTrust();
            sumStability += town.getStability();
            sumHealthy += result.healthyTimeFraction();

            if (result.sustainedAtEnd()) {
                sustained++;
            }
            if (result.everCollapsed()) {
                collapsed++;
            }
            if (result.reached()) {
                successes++;
                int time = result.timeToReach();
                totalTime += time;
                sumTimeSq += (double) time * time;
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
                scenario,
                strategy,
                condition,
                runs,
                maxTime,
                successes,
                sustained,
                collapsed,
                totalTime,
                sumTimeSq,
                sumHealthy,
                successes == 0 ? OptionalInt.empty() : OptionalInt.of(minTime),
                successes == 0 ? OptionalInt.empty() : OptionalInt.of(maxSuccessTime),
                runs == 0 ? 0.0 : sumProduction / divisor,
                runs == 0 ? 0.0 : sumLegal / divisor,
                runs == 0 ? 0.0 : sumTrust / divisor,
                runs == 0 ? 0.0 : sumStability / divisor
        );
    }
}
