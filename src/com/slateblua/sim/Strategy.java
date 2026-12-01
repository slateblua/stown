package com.slateblua.sim;

public interface Strategy {
    String name();

    Action choose(Town town);

    default void adjustCoefficients(Town town, Action action, LotkaVolterraSystem system) {
        action.applyEffect(system);
    }
}
