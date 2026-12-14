package com.optiserve.common.db;

import com.optiserve.common.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The JDBC steps every DAO needs, written once:
 * open a connection, prepare the statement, fill the ? marks, run it, read the rows, close.
 * try-with-resources closes everything, also when an error happens.
 */
public class JdbcHelper {

    private final ConnectionProvider connections;

    public JdbcHelper(ConnectionProvider connections) {
        this.connections = connections;
    }

    /** SELECT that returns any number of rows. */
    public <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapper.mapRow(rs));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** SELECT that returns one row or nothing. */
    public <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        return queryList(sql, mapper, params).stream().findFirst();
    }

    /** SELECT that returns one number, for example COUNT(*). */
    public long queryLong(String sql, Object... params) {
        return queryOne(sql, rs -> rs.getLong(1), params).orElse(0L);
    }

    /** INSERT ... RETURNING *: returns the saved row with its new id, code and timestamps. */
    public <T> T insert(String sql, RowMapper<T> mapper, Object... params) {
        return queryOne(sql, mapper, params)
                .orElseThrow(() -> new DataAccessException("Insert returned no row"));
    }

    /** UPDATE or DELETE: returns how many rows changed. */
    public int update(String sql, Object... params) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Reads a SMALLINT column; null stays null. */
    public static Short getShort(ResultSet rs, String column) throws SQLException {
        short value = rs.getShort(column);
        return rs.wasNull() ? null : value;
    }

    /** Reads a text column into an enum; null stays null. */
    public static <E extends Enum<E>> E getEnum(ResultSet rs, String column, Class<E> type) throws SQLException {
        String value = rs.getString(column);
        return value == null ? null : Enum.valueOf(type, value);
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            if (value == null) {
                ps.setNull(i + 1, Types.NULL);
            } else if (value instanceof Enum<?> constant) {
                ps.setString(i + 1, constant.name());
            } else {
                ps.setObject(i + 1, value);
            }
        }
    }

    /** Keeps PostgreSQL's own message (which rule failed) but puts it on one line. */
    private static DataAccessException translate(SQLException e) {
        String message = String.valueOf(e.getMessage()).replace("\n  Detail:", " -").replace("\n", " ");
        return new DataAccessException(message, e);
    }
}
