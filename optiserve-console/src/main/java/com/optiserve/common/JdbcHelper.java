package com.optiserve.common;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Small JDBC helper used by all DAO impl classes, so each DAO only holds its SQL
 * and its row mapping. Every method opens a connection, runs one PreparedStatement
 * and closes everything (try-with-resources).
 *
 * Next sprint the same DAO code moves to Spring's JdbcTemplate, which offers the
 * same three calls: query(...), queryForObject(...) and update(...).
 */
public final class JdbcHelper {

    private JdbcHelper() {
    }

    /** SELECT returning many rows. */
    public static <T> List<T> queryForList(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapper.mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** SELECT returning zero or one row. */
    public static <T> Optional<T> queryForOptional(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = queryForList(sql, mapper, params);
        if (list.size() > 1) {
            throw new DataAccessException("Expected one row but got " + list.size());
        }
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    /** SELECT returning one number, e.g. COUNT(*). */
    public static long queryForLong(String sql, Object... params) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** INSERT ... RETURNING * : returns the saved row (with its new id, code and timestamps). */
    public static <T> T insertReturning(String sql, RowMapper<T> mapper, Object... params) {
        return queryForOptional(sql, mapper, params)
                .orElseThrow(() -> new DataAccessException("Insert returned no row"));
    }

    /** INSERT / UPDATE / DELETE: returns the number of rows changed. */
    public static int update(String sql, Object... params) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    // ---------------------------------------------------------------- binding

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            int index = i + 1;
            if (value == null) {
                ps.setNull(index, Types.NULL);
            } else if (value instanceof Enum<?> e) {
                ps.setString(index, e.name());          // enums are stored as VARCHAR
            } else {
                ps.setObject(index, value);             // Long, Integer, Short, String, Boolean,
            }                                           // LocalDate, LocalTime, OffsetDateTime, BigDecimal
        }
    }

    // ---------------------------------------------------------------- reading nullable columns

    public static Long getLong(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, Long.class);
    }

    public static Integer getInt(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, Integer.class);
    }

    public static Short getShort(ResultSet rs, String column) throws SQLException {
        int v = rs.getInt(column);
        return rs.wasNull() ? null : (short) v;
    }

    public static Boolean getBoolean(ResultSet rs, String column) throws SQLException {
        boolean v = rs.getBoolean(column);
        return rs.wasNull() ? null : v;
    }

    public static <E extends Enum<E>> E getEnum(ResultSet rs, String column, Class<E> type) throws SQLException {
        String v = rs.getString(column);
        return v == null ? null : Enum.valueOf(type, v);
    }

    // ---------------------------------------------------------------- errors

    /** Wraps SQLException, keeping PostgreSQL's own message (e.g. which constraint failed). */
    private static DataAccessException translate(SQLException e) {
        String msg = e.getMessage();
        if (msg != null) {
            int detail = msg.indexOf("\n  Detail:");
            if (detail > 0) {
                msg = msg.substring(0, detail) + " (" + msg.substring(detail + 10).trim() + ")";
            }
            msg = msg.replace("\n", " ");
        }
        return new DataAccessException(msg, e);
    }
}
