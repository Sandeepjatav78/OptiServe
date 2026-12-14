package com.optiserve.common.util;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/** Prints rows as a simple text table in the console. */
public final class TablePrinter {

    private static final int MAX_WIDTH = 24;
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private TablePrinter() {
    }

    public static String text(Object value) {
        if (value == null) {
            return "-";
        }
        if (value instanceof OffsetDateTime t) {
            return t.atZoneSameInstant(ZoneId.systemDefault()).format(TS);
        }
        String s = String.valueOf(value).replace('\n', ' ');
        return s.length() > MAX_WIDTH ? s.substring(0, MAX_WIDTH - 1) + "~" : s;
    }

    /** toCells turns one object into the values of one table line, in the same order as headers. */
    public static <T> void print(String[] headers, List<T> items, Function<T, Object[]> toCells) {
        List<Object[]> rows = items.stream().map(toCells).toList();
        if (rows.isEmpty()) {
            System.out.println("  (no rows)");
            return;
        }
        int[] width = new int[headers.length];
        for (int c = 0; c < headers.length; c++) {
            width[c] = headers[c].length();
        }
        for (Object[] row : rows) {
            for (int c = 0; c < headers.length; c++) {
                width[c] = Math.max(width[c], text(row[c]).length());
            }
        }
        StringBuilder line = new StringBuilder("+");
        for (int w : width) {
            line.append("-".repeat(w + 2)).append('+');
        }
        System.out.println(line);
        printRow(headers, width);
        System.out.println(line);
        for (Object[] row : rows) {
            String[] cells = new String[row.length];
            for (int c = 0; c < row.length; c++) {
                cells[c] = text(row[c]);
            }
            printRow(cells, width);
        }
        System.out.println(line);
        System.out.println("  " + rows.size() + " row(s)");
    }

    private static void printRow(String[] cells, int[] width) {
        StringBuilder sb = new StringBuilder("|");
        for (int c = 0; c < width.length; c++) {
            sb.append(' ').append(String.format("%-" + width[c] + "s", cells[c])).append(" |");
        }
        System.out.println(sb);
    }
}
