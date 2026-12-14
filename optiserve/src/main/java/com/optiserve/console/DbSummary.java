package com.optiserve.console;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.common.util.TablePrinter;

import java.util.List;

/** Row count of all 29 tables. It also proves that the database connection works. */
public class DbSummary {

    static final List<String> TABLES = List.of(
            "users", "user_floors",
            "shifts", "skills", "employees", "employee_skills", "attendance",
            "task_templates", "template_skills", "tasks", "task_history", "escalations",
            "mode_weights", "engine_settings", "assignments", "assignment_scores",
            "rooms", "guests", "bookings", "service_requests", "inspections",
            "vendors", "items", "floor_stock", "internal_requests", "vendor_orders",
            "energy_readings", "maintenance_requests",
            "notifications");

    private final JdbcHelper jdbc;

    public DbSummary(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public void show() {
        TablePrinter.print(new String[] {"table", "rows"}, TABLES,
                table -> new Object[] {table, jdbc.queryLong("SELECT COUNT(*) FROM " + table)});
    }
}
