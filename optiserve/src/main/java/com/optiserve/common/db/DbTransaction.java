package com.optiserve.common.db;

import com.optiserve.common.exception.DataAccessException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

/**
 * The real Transaction. It is also the ConnectionProvider that all DAOs use:
 *  - normally it gives every DAO call its own new connection;
 *  - while a transaction is running it gives all DAO calls the same connection,
 *    so their changes are saved (commit) or undone (rollback) together.
 */
public class DbTransaction implements Transaction, ConnectionProvider {

    private final ConnectionProvider connections;

    /** The connection of the running transaction. null when no transaction is running. */
    private Connection current;

    public DbTransaction(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public Connection getConnection() throws SQLException {
        if (current != null) {
            return current;
        }
        return connections.getConnection();
    }

    @Override
    public <T> T call(Supplier<T> work) {
        if (current != null) {
            return work.get();                      // already inside a transaction: just join it
        }

        try (Connection con = connections.getConnection()) {
            con.setAutoCommit(false);
            current = withoutClose(con);
            try {
                T result = work.get();
                con.commit();
                return result;
            } catch (RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                current = null;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** The DAOs close their connection after every call. In a transaction that must not happen yet, so close() does nothing here. */
    private Connection withoutClose(Connection con) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        return null;
                    }
                    try {
                        return method.invoke(con, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }
}
