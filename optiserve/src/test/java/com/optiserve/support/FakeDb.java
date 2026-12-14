package com.optiserve.support;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** A pretend database made with Mockito, so the DAO tests need no real PostgreSQL. Every query returns one row. */
public class FakeDb {

    private final Connection connection = mock(Connection.class);
    private final PreparedStatement statement = mock(PreparedStatement.class);
    private final ResultSet resultSet = mock(ResultSet.class);

    public FakeDb() {
        try {
            when(connection.prepareStatement(anyString())).thenReturn(statement);
            when(statement.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true, false);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    public JdbcHelper jdbc() {
        ConnectionProvider provider = () -> connection;
        return new JdbcHelper(provider);
    }

    public void returnsString(String column, String value) throws SQLException {
        when(resultSet.getString(column)).thenReturn(value);
    }

    public void returnsShort(String column, short value) throws SQLException {
        when(resultSet.getShort(column)).thenReturn(value);
    }

    public <T> void returnsObject(String column, Class<T> type, T value) throws SQLException {
        when(resultSet.getObject(column, type)).thenReturn(value);
    }

    public void changesRows(int rows) throws SQLException {
        when(statement.executeUpdate()).thenReturn(rows);
    }

    /** Fails the test unless a statement containing this text was prepared. */
    public void verifySql(String fragment) throws SQLException {
        verify(connection).prepareStatement(contains(fragment));
    }
}
