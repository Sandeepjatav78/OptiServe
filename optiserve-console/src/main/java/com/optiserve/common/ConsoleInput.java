package com.optiserve.common;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Reads typed values from the console.
 *
 * Every read method takes the current value (null when adding a new row):
 *   - press Enter          keeps the current value (or skips an optional field)
 *   - type  -              clears an optional field (sets NULL)
 */
public final class ConsoleInput {

    private static final Scanner SC = new Scanner(System.in);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ConsoleInput() {
    }

    /** Reads one raw line; returns null when the input stream has ended. */
    public static String line(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {
            return null;
        }
        return SC.nextLine().trim();
    }

    public static int menuChoice() {
        String s = line("Choose: ");
        if (s == null) {
            return 0;                                   // end of input -> go back / exit
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void pause() {
        line("(press Enter to continue)");
    }

    // ------------------------------------------------------------------ generic reader

    private static <T> T read(String label, boolean required, T current, String hint, Function<String, T> parser) {
        while (true) {
            StringBuilder p = new StringBuilder("  ").append(label);
            if (hint != null) {
                p.append(" [").append(hint).append(']');
            }
            if (current != null) {
                p.append(" (now: ").append(current).append(')');
            } else if (!required) {
                p.append(" (optional)");
            }
            p.append(": ");

            String s = line(p.toString());
            if (s == null) {
                throw new IllegalStateException("Input ended");
            }
            if (s.isEmpty()) {
                if (current != null || !required) {
                    return current;
                }
                System.out.println("    This field is required.");
                continue;
            }
            if (s.equals("-")) {
                if (!required) {
                    return null;
                }
                System.out.println("    This field cannot be empty.");
                continue;
            }
            try {
                return parser.apply(s);
            } catch (RuntimeException e) {
                System.out.println("    Invalid value: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ typed readers

    public static String readString(String label, boolean required, String current) {
        return read(label, required, current, null, s -> s);
    }

    public static Long readLong(String label, boolean required, Long current) {
        return read(label, required, current, "number", Long::valueOf);
    }

    public static Integer readInt(String label, boolean required, Integer current) {
        return read(label, required, current, "number", Integer::valueOf);
    }

    public static Short readShort(String label, boolean required, Short current) {
        return read(label, required, current, "number", Short::valueOf);
    }

    public static BigDecimal readDecimal(String label, boolean required, BigDecimal current) {
        return read(label, required, current, "decimal", BigDecimal::new);
    }

    public static Boolean readBoolean(String label, boolean required, Boolean current) {
        return read(label, required, current, "y/n", s -> {
            switch (s.toLowerCase()) {
                case "y": case "yes": case "true": case "1": return Boolean.TRUE;
                case "n": case "no": case "false": case "0": return Boolean.FALSE;
                default: throw new IllegalArgumentException("type y or n");
            }
        });
    }

    public static LocalDate readDate(String label, boolean required, LocalDate current) {
        return read(label, required, current, "yyyy-mm-dd or today", s ->
                s.equalsIgnoreCase("today") ? LocalDate.now() : parse(() -> LocalDate.parse(s)));
    }

    public static LocalTime readTime(String label, boolean required, LocalTime current) {
        return read(label, required, current, "hh:mm", s -> parse(() -> LocalTime.parse(s)));
    }

    public static OffsetDateTime readTimestamp(String label, boolean required, OffsetDateTime current) {
        return read(label, required, current, "yyyy-mm-dd hh:mm or now", s -> {
            if (s.equalsIgnoreCase("now")) {
                return OffsetDateTime.now();
            }
            LocalDateTime ldt = parse(() -> LocalDateTime.parse(s, TS_FORMAT));
            return ldt.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        });
    }

    public static <E extends Enum<E>> E readEnum(String label, boolean required, E current, Class<E> type) {
        E[] values = type.getEnumConstants();
        StringBuilder hint = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                hint.append(", ");
            }
            hint.append(i + 1).append('=').append(values[i].name());
        }
        return read(label, required, current, hint.toString(), s -> {
            try {
                int n = Integer.parseInt(s);
                if (n >= 1 && n <= values.length) {
                    return values[n - 1];
                }
            } catch (NumberFormatException ignored) {
                // not a number: try the name
            }
            return Enum.valueOf(type, s.toUpperCase());
        });
    }

    private static <T> T parse(java.util.function.Supplier<T> s) {
        try {
            return s.get();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("wrong format");
        }
    }
}
