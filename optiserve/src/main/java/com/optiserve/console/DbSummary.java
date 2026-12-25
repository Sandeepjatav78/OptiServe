package com.optiserve.console;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.common.util.TablePrinter;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Row count of all 29 tables. It also proves that the database connection works. */
public class DbSummary {

    private static final List<String> TABLES = List.of(
            "users", "user_floors",
            "shifts", "skills", "employees", "employee_skills", "attendance",
            "task_templates", "template_skills", "tasks", "task_history", "escalations",
            "mode_weights", "engine_settings", "assignments", "assignment_scores",
            "rooms", "guests", "bookings", "service_requests", "inspections",
            "vendors", "items", "floor_stock", "internal_requests", "vendor_orders",
            "energy_readings", "maintenance_requests",
            "notifications");

    private final ConnectionProvider connections;

    public DbSummary(ConnectionProvider connections) {
        this.connections = connections;
    }

    public void show() {
        TablePrinter.print(new String[] {"table", "rows"}, TABLES, table -> new Object[] {table, countRows(table)});
    }

    private long countRows(String table) {
        try (Connection con = connections.getConnection();
             Statement statement = con.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
