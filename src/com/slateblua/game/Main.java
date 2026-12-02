package com.slateblua.game;

import com.slateblua.sim.OutcomeCondition;
import com.slateblua.sim.scenario.Scenarios;
import com.slateblua.sim.scenario.model.Scenario;
import com.slateblua.sim.Simulation;
import com.slateblua.sim.SimulationReport;
import com.slateblua.sim.Strategies;
import com.slateblua.sim.Strategy;
import com.slateblua.sim.Town;

import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final int DEFAULT_RUNS = 1000;
    private static final int DEFAULT_MAX_TIME = 100;

    public static void main(String[] args) {
        final Simulation simulation = new Simulation();

        final List<Scenario> scenarios = List.of(
                Scenarios.postCrisis
        );

        final List<Strategy> strategies = Strategies.all();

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
                }
        );

        for (Scenario scenario : scenarios) {
            SimulationReport.printScenarioHeader(System.out, scenario, DEFAULT_RUNS, DEFAULT_MAX_TIME);
            for (OutcomeCondition outcome : outcomes) {
                List<Simulation.Summary> summaries = new ArrayList<>();
                for (Strategy strategy : strategies) {
                    summaries.add(simulation.runBatch(
                            scenario, strategy, outcome, DEFAULT_RUNS, DEFAULT_MAX_TIME
                    ));
                }
                SimulationReport.printOutcomeTable(System.out, outcome, summaries);
            }
        }
    }
}
