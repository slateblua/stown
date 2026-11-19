public interface Strategy {
    String name();

    Action choose(Town town);
}