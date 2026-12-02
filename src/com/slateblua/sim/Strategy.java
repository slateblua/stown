package com.slateblua.sim;

public interface Strategy {
    String name();

    Action choose(Town town, Action previousAction);

    /**
     * Optional structural adjustments to the baseline Lotka-Volterra system.
     * Action effects and policy constraints are applied separately by {@link Simulation}.
     */
    default void adjustStructuralCoefficients(Town town, LotkaVolterraSystem system) {
    }
}
