import java.util.List;

public class Main {
    public static void main(String[] args) {
        int runs = 1000;
        int maxTime = 100;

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
            System.out.println("\n" +
                    "Outcome: " + outcome.name());

            System.out.printf(
                    "%-15s %12s %18s%n",
                    "Strategy", "Success rate", "Avg. time to success"
            );

            for (Strategy strategy : strategies) {
                int successes = 0;
                long totalTime = 0;

                for (int run = 0; run < runs; run++) {
                    Simulation.Result result = simulation.run(
                            strategy,
                            outcome,
                            maxTime,
                            run
                    );

                    if (result.reached()) {
                        successes++;
                        totalTime += result.time();
                    }
                }

                double successRate = 100.0 * successes / runs;

                String averageTime = successes == 0
                        ? "N/A"
                        : String.format(
                        "%.2f",
                        (double) totalTime / successes
                );

                System.out.printf(
                        "%-15s %11.2f%% %18s%n",
                        strategy.name(),
                        successRate,
                        averageTime
                );
            }
        }
    }
}