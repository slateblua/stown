public interface OutcomeCondition {
    String name();

    boolean isMet(Town town);
}