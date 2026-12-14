package com.optiserve.console.menu;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Small messages used by all menus. */
public final class MenuSupport {

    private MenuSupport() {
    }

    public static <T> void showOne(Optional<T> row, Consumer<List<T>> printer) {
        row.ifPresentOrElse(found -> printer.accept(List.of(found)), MenuSupport::notFound);
    }

    public static void showChanged(boolean changed) {
        System.out.println(changed ? "Done." : "Nothing changed (no matching row, or not allowed in its current state).");
    }

    public static void showCount(long count) {
        System.out.println("Rows: " + count);
    }

    public static void notFound() {
        System.out.println("No row found.");
    }
}
