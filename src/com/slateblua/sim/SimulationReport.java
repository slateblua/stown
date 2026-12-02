package com.slateblua.sim;

import com.slateblua.sim.scenario.model.Scenario;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Formats and prints structured simulation reports with aligned tables and scenario metadata.
 */
public final class SimulationReport {
    private SimulationReport() {}

    public enum Alignment {
        LEFT,
        RIGHT
    }

    public static void printScenarioHeader(PrintStream out, Scenario scenario, int runs, int maxTime) {
        out.println();
        out.printf(
                "=== Scenario: %s (init=%s, shockRate=%.2f, runs=%,d, horizon=%d) ===%n",
                scenario.name(),
                scenario.createInitialTown(),
                scenario.baseShockRate(),
                runs,
                maxTime
        );
    }

    public static void printOutcomeTable(PrintStream out, OutcomeCondition outcome, List<Simulation.Summary> summaries) {
        out.println();
        out.println("Outcome: " + outcome.name());
        out.print(buildOutcomeTable(summaries).render());
    }

    public static TextTable buildOutcomeTable(List<Simulation.Summary> summaries) {
        final TextTable table = new TextTable()
                .addColumn("Strategy", Alignment.LEFT)
                .addColumn("Reached%", Alignment.RIGHT)
                .addColumn("Sustained%", Alignment.RIGHT)
                .addColumn("Time (mean±sd)", Alignment.RIGHT)
                .addColumn("Collapse%", Alignment.RIGHT)
                .addColumn("Healthy%", Alignment.RIGHT)
                .addColumn("Prod", Alignment.RIGHT)
                .addColumn("Legal", Alignment.RIGHT)
                .addColumn("Trust", Alignment.RIGHT)
                .addColumn("Stab", Alignment.RIGHT);

        for (Simulation.Summary summary : summaries) {
            final String timeSummary = summary.averageTimeToSuccess().isPresent()
                    ? String.format(
                            "%.1f ± %.1f",
                            summary.averageTimeToSuccess().getAsDouble(),
                            summary.stdDevTimeToSuccess().orElse(0.0)
                    )
                    : "N/A";

            table.addRow(
                    summary.strategy().name(),
                    String.format("%.1f%%", summary.successRate()),
                    String.format("%.1f%%", summary.sustainedRate()),
                    timeSummary,
                    String.format("%.1f%%", summary.collapseRate()),
                    String.format("%.1f%%", summary.healthyRate()),
                    String.format("%.2f", summary.avgProduction()),
                    String.format("%.2f", summary.avgLegal()),
                    String.format("%.2f", summary.avgTrust()),
                    String.format("%.2f", summary.avgStability())
            );
        }

        return table;
    }

    /**
     * Lightweight box-drawing table renderer with automatic column width calculation.
     */
    public static final class TextTable {
        private record Column(String header, Alignment alignment) {}

        private final List<Column> columns = new ArrayList<>();
        private final List<List<String>> rows = new ArrayList<>();

        public TextTable addColumn(String header, Alignment alignment) {
            columns.add(new Column(header, alignment));
            return this;
        }

        public void addRow(String... values) {
            if (values.length != columns.size()) {
                throw new IllegalArgumentException(
                        "Expected %d columns, got %d".formatted(columns.size(), values.length)
                );
            }
            List<String> row = new ArrayList<>(values.length);
            for (String value : values) {
                row.add(value == null ? "" : value);
            }
            rows.add(row);
        }

        public String render() {
            int[] widths = computeWidths();
            StringBuilder sb = new StringBuilder();

            appendBorder(sb, widths, '┌', '┬', '┐');
            appendRow(sb, widths, columns.stream().map(Column::header).toList(), true);
            appendBorder(sb, widths, '├', '┼', '┤');
            for (List<String> row : rows) {
                appendRow(sb, widths, row, false);
            }
            appendBorder(sb, widths, '└', '┴', '┘');

            return sb.toString();
        }

        private int[] computeWidths() {
            int[] widths = new int[columns.size()];
            for (int i = 0; i < columns.size(); i++) {
                widths[i] = columns.get(i).header().length();
            }
            for (List<String> row : rows) {
                for (int i = 0; i < columns.size(); i++) {
                    widths[i] = Math.max(widths[i], row.get(i).length());
                }
            }
            return widths;
        }

        private void appendBorder(StringBuilder sb, int[] widths, char left, char join, char right) {
            sb.append(left);
            for (int i = 0; i < widths.length; i++) {
                sb.repeat("─", widths[i] + 2);
                sb.append(i == widths.length - 1 ? right : join);
            }
            sb.append(System.lineSeparator());
        }

        private void appendRow(StringBuilder sb, int[] widths, List<String> values, boolean isHeader) {
            sb.append('│');
            for (int i = 0; i < columns.size(); i++) {
                Alignment alignment = isHeader ? Alignment.LEFT : columns.get(i).alignment();
                String cell = pad(values.get(i), widths[i], alignment);
                sb.append(' ').append(cell).append(' ').append('│');
            }
            sb.append(System.lineSeparator());
        }

        private static String pad(String value, int width, Alignment alignment) {
            int padding = width - value.length();
            if (padding <= 0) {
                return value;
            }
            return alignment == Alignment.RIGHT
                    ? " ".repeat(padding) + value
                    : value + " ".repeat(padding);
        }
    }
}
