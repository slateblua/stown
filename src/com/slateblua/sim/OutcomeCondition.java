package com.slateblua.sim;

public interface OutcomeCondition {
    String name();

    boolean isMet(Town town);
}
