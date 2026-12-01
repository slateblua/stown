package com.slateblua.sim;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Formats and prints structured simulation reports with aligned tables and context metadata.
 */
public final class SimulationReport {
    private SimulationReport() {}

    public enum Alignment {
        LEFT,
        RIGHT
    }

    /**
     * Prints a complete simulation report containing run configuration and one table per outcome.
     */
    public static void print(
            PrintStream out,
            int runs,
            int maxTime,
            Simulation.Summary summary
    ) {
        out.println();
        out.printf("Runs per strategy  : %,d%n", runs);
        out.printf("Max time horizon   : %,d steps%n", maxTime);

        OutcomeCondition outcome = summary.condition();
        out.println();
        out.println("Outcome: " + outcome.name());
        out.print(buildOutcomeTable(summary).render());


        out.println();
    }

    /**
     * Builds a formatted table for a list of strategy summaries sharing an outcome condition.
     */
    public static TextTable buildOutcomeTable(Simulation.Summary summary) {
        final TextTable table = new TextTable()
                .addColumn("Strategy", Alignment.LEFT)
                .addColumn("Successes", Alignment.RIGHT)
                .addColumn("Success Rate", Alignment.RIGHT)
                .addColumn("Avg Time (steps)", Alignment.RIGHT)
                .addColumn("Range (steps)", Alignment.RIGHT)
                .addColumn("Prod", Alignment.RIGHT)
                .addColumn("Legal", Alignment.RIGHT)
                .addColumn("Trust", Alignment.RIGHT)
                .addColumn("Stab", Alignment.RIGHT);

        final String successes = String.format("%,d / %,d", summary.successes(), summary.runs());

        final String rate = String.format("%.2f%%", summary.successRate());

        final String avgTime = summary.averageTimeToSuccess().isPresent()
                ? String.format("%.2f", summary.averageTimeToSuccess().getAsDouble())
                : "N/A";

        final String range = summary.minSuccessTime().isPresent() && summary.maxSuccessTime().isPresent()
                ? String.format("%d - %d", summary.minSuccessTime().getAsInt(), summary.maxSuccessTime().getAsInt())
                : "N/A";

        table.addRow(
                summary.strategy().name(),
                successes,
                rate,
                avgTime,
                range,
                String.format("%.2f", summary.avgProduction()),
                String.format("%.2f", summary.avgLegal()),
                String.format("%.2f", summary.avgTrust()),
                String.format("%.2f", summary.avgStability())
        );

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
