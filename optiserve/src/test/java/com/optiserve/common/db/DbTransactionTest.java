package com.optiserve.common.db;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class DbTransactionTest {

    private final Connection connection = mock(Connection.class);
    private final DbTransaction transaction = new DbTransaction(() -> connection);

    @Test
    void savesEverythingWhenTheWorkSucceeds() throws SQLException {
        String result = transaction.call(() -> "done");

        assertEquals("done", result);
        verify(connection).setAutoCommit(false);
        verify(connection).commit();
        verify(connection, never()).rollback();
        verify(connection).close();
    }

    @Test
    void undoesEverythingWhenTheWorkFails() throws SQLException {
        assertThrows(IllegalStateException.class, () -> transaction.call(() -> {
            throw new IllegalStateException("boom");
        }));

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void allCallsInsideUseTheSameConnectionAndDoNotCloseIt() throws SQLException {
        transaction.run(() -> {
            try {
                Connection first = transaction.getConnection();
                Connection second = transaction.getConnection();
                assertSame(first, second);
                first.close();                       // a DAO closes its connection after every call
                verify(connection, never()).close();
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
        });

        verify(connection).commit();
    }

    @Test
    void outsideATransactionEveryCallGetsTheRealConnection() throws SQLException {
        assertSame(connection, transaction.getConnection());
    }
}
