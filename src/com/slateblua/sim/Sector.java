package com.slateblua.sim;

public enum Sector {
    PRODUCTION(0),
    LEGAL(1),
    TRUST(2),
    STABILITY(3);

    public static final int COUNT = values().length;

    private final int index;

    Sector(int index) {
        this.index = index;
    }

    // Could use ordinal(), but this results in a clearer naming
    public int index() {
        return index;
    }
}
