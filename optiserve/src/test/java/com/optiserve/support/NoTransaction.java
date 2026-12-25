package com.optiserve.support;

import com.optiserve.common.db.Transaction;

import java.util.function.Supplier;

/** A Transaction for unit tests: it just runs the work, because the DAOs are mocks. */
public class NoTransaction implements Transaction {

    @Override
    public <T> T call(Supplier<T> work) {
        return work.get();
    }
}
