package com.slateblua.sim.scenario;

import com.slateblua.sim.scenario.model.Scenario;

public class Scenarios {
    private Scenarios() {}

    public static final Scenario baseline =
            new Scenario(
                    "Baseline",
                    new double[]{0.50, 0.50, 0.50, 0.50},
                    0.20,
                    1.20,
                    1.00
            );

    public static final Scenario postCrisis = new Scenario(
            "Post-Crisis",
            new double[]{0.30, 0.35, 0.25, 0.25},
            0.30,
            1.50,
            1.10
    );

    public static final Scenario boomingFragile =
            new Scenario(
                    "Booming & Fragile",
                    new double[]{0.75, 0.30, 0.35, 0.30},
                    0.25,
                    1.80,
                    1.15
            );

    public static final Scenario overRegulated =
            new Scenario(
                    "Over-Regulated",
                    new double[]{0.25, 0.75, 0.55, 0.60},
                    0.15,
                    1.00,
                    0.90
            );

}
