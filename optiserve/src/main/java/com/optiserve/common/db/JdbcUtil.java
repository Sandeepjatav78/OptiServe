package com.optiserve.common.db;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Two small jobs the DAOs need: enums are stored as text, and a SMALLINT column can be NULL. */
public final class JdbcUtil {

    private JdbcUtil() {
    }

    /** The text to store for an enum value (null stays null). */
    public static String name(Enum<?> value) {
        return value == null ? null : value.name();
    }

    /** Reads a text column back into an enum value (null stays null). */
    public static <E extends Enum<E>> E getEnum(ResultSet rs, String column, Class<E> type) throws SQLException {
        String text = rs.getString(column);
        return text == null ? null : Enum.valueOf(type, text);
    }

    /** Reads a SMALLINT column. rs.getShort gives 0 for NULL, so ask wasNull() too. */
    public static Short getShort(ResultSet rs, String column) throws SQLException {
        short value = rs.getShort(column);
        return rs.wasNull() ? null : value;
    }
}
