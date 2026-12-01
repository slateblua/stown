package com.slateblua.game;

import com.slateblua.sim.OutcomeCondition;
import com.slateblua.sim.Simulation;
import com.slateblua.sim.SimulationReport;
import com.slateblua.sim.Strategies;
import com.slateblua.sim.Town;

public class Main {
    private static final int DEFAULT_RUNS = 1000;
    private static final int DEFAULT_MAX_TIME = 100;

    public static void main(String[] args) {
        // Entry point, you can use this as a sandbox
        final Simulation simulation = new Simulation();

        final OutcomeCondition outcomeCondition = new OutcomeCondition() {
            @Override
            public String name() {
                return "Production >= 0.80";
            }

            @Override
            public boolean isMet(Town town) {
                return town.getProduction() >= 0.80;
            }
        };

        final Simulation.Summary summary = simulation.runBatch(
                Strategies.economic(), outcomeCondition, DEFAULT_RUNS, DEFAULT_MAX_TIME
        );
        // Formatted information about the run
        SimulationReport.print(System.out, DEFAULT_RUNS, DEFAULT_MAX_TIME, summary);
    }
}
