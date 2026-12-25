package com.optiserve.common.db;

import java.util.function.Supplier;

/**
 * Runs several database steps as one unit: either all of them are saved, or (if one fails) none.
 * Example: a check-out updates the booking, the room and creates a task. They must not be saved half-way.
 */
public interface Transaction {

    /** Runs the work and returns its result. Saves everything at the end, or undoes everything if an exception is thrown. */
    <T> T call(Supplier<T> work);

    /** Same as call, for work that returns nothing. */
    default void run(Runnable work) {
        call(() -> {
            work.run();
            return null;
        });
    }
}
