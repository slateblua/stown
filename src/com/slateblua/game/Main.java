package com.slateblua.game;

import com.slateblua.sim.OutcomeCondition;
import com.slateblua.sim.Simulation;
import com.slateblua.sim.Strategies;
import com.slateblua.sim.Strategy;
import com.slateblua.sim.Town;

import java.util.List;

public class Main {
    private static final int DEFAULT_RUNS = 1000;
    private static final int DEFAULT_MAX_TIME = 100;

    public static void main(String[] args) {
        final List<Strategy> strategies = List.of(
                Strategies.economic(),
                Strategies.justiceFirst(),
                Strategies.balanced()
        );

        final List<OutcomeCondition> outcomes = List.of(
                new OutcomeCondition() {
                    @Override
                    public String name() {
                        return "Production >= 0.80";
                    }

                    @Override
                    public boolean isMet(Town town) {
                        return town.getProduction() >= 0.80;
                    }
                },
                new OutcomeCondition() {
                    @Override
                    public String name() {
                        return "All variables >= 0.60";
                    }

                    @Override
                    public boolean isMet(Town town) {
                        return town.getTrust() >= 0.60
                                && town.getProduction() >= 0.60
                                && town.getLegal() >= 0.60
                                && town.getStability() >= 0.60;
                    }
                }
        );

        final Simulation simulation = new Simulation();

        for (OutcomeCondition outcome : outcomes) {
            printOutcomeHeader(outcome);

            for (Strategy strategy : strategies) {
                Simulation.Summary summary = simulation.runBatch(
                        strategy,
                        outcome,
                        DEFAULT_RUNS,
                        DEFAULT_MAX_TIME
                );
                printSummaryRow(summary);
            }
        }
    }

    private static void printOutcomeHeader(OutcomeCondition outcome) {
        System.out.println("\nOutcome: " + outcome.name());
        System.out.printf(
                "%-15s %12s %18s%n",
                "Strategy", "Success rate", "Avg. time to success"
        );
    }

    private static void printSummaryRow(Simulation.Summary summary) {
        var avg = summary.averageTimeToSuccess();
        String averageTime = avg.isPresent()
                ? String.format("%.2f", avg.getAsDouble())
                : "N/A";

        System.out.printf(
                "%-15s %11.2f%% %18s%n",
                summary.strategy().name(),
                summary.successRate(),
                averageTime
        );
    }
}
