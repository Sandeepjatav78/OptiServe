package com.optiserve.notification.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.notification.dao.NotificationDao;
import com.optiserve.notification.entity.Notification;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the notifications table. */
public class NotificationDaoImpl implements NotificationDao {

    private static final String SELECT = "SELECT * FROM notifications";

    private final JdbcHelper jdbc;

    public NotificationDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Notification insert(Notification row) {
        String sql = "INSERT INTO notifications (user_id, message, link) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getUserId(), row.getMessage(), row.getLink());
    }

    public Optional<Notification> findById(Long notificationId) {
        return jdbc.queryOne(SELECT + " WHERE notification_id = ?", this::mapRow, notificationId);
    }

    public List<Notification> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY notification_id", this::mapRow);
    }

    public boolean update(Notification row) {
        String sql = "UPDATE notifications SET user_id = ?, message = ?, link = ?, read_at = ? "
                + "WHERE notification_id = ?";
        return jdbc.update(sql, row.getUserId(), row.getMessage(), row.getLink(), row.getReadAt(), row.getNotificationId()) > 0;
    }

    public boolean deleteById(Long notificationId) {
        return jdbc.update("DELETE FROM notifications WHERE notification_id = ?", notificationId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM notifications");
    }

    public List<Notification> findByUser(Long userId) {
        return jdbc.queryList(SELECT + " WHERE user_id = ? ORDER BY notification_id", this::mapRow, userId);
    }

    public List<Notification> findUnreadByUser(Long userId) {
        return jdbc.queryList(SELECT + " WHERE user_id = ? AND read_at IS NULL ORDER BY notification_id", this::mapRow, userId);
    }

    public boolean markRead(Long notificationId) {
        String sql = "UPDATE notifications SET read_at = now() "
                + "WHERE notification_id = ? AND read_at IS NULL";
        return jdbc.update(sql, notificationId) > 0;
    }

    public int markAllRead(Long userId) {
        String sql = "UPDATE notifications SET read_at = now() "
                + "WHERE user_id = ? AND read_at IS NULL";
        return jdbc.update(sql, userId);
    }

    /** Turns the current database row into an object. */
    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification row = new Notification();
        row.setNotificationId(rs.getObject("notification_id", Long.class));
        row.setUserId(rs.getObject("user_id", Long.class));
        row.setMessage(rs.getString("message"));
        row.setLink(rs.getString("link"));
        row.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        row.setReadAt(rs.getObject("read_at", OffsetDateTime.class));
        return row;
    }
}
