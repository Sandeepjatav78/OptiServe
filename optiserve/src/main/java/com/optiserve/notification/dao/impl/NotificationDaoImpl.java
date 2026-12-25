package com.optiserve.notification.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.notification.dao.NotificationDao;
import com.optiserve.notification.entity.Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the notifications table with plain JDBC. */
public class NotificationDaoImpl implements NotificationDao {
    private final ConnectionProvider connections;

    public NotificationDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Notification insert(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, message, link) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, notification.getUserId());
            ps.setString(2, notification.getMessage());
            ps.setString(3, notification.getLink());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Notification> findById(Long notificationId) {
        String sql = "SELECT * FROM notifications "
                + "WHERE notification_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, notificationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Notification> findAll() {
        String sql = "SELECT * FROM notifications "
                + "ORDER BY notification_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Notification> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Notification notification) {
        String sql = "UPDATE notifications "
                + "SET user_id = ?, message = ?, link = ?, read_at = ? "
                + "WHERE notification_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, notification.getUserId());
            ps.setString(2, notification.getMessage());
            ps.setString(3, notification.getLink());
            ps.setObject(4, notification.getReadAt());
            ps.setObject(5, notification.getNotificationId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long notificationId) {
        String sql = "DELETE FROM notifications "
                + "WHERE notification_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, notificationId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM notifications";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Notification> findByUser(Long userId) {
        String sql = "SELECT * FROM notifications "
                + "WHERE user_id = ? "
                + "ORDER BY notification_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Notification> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Notification> findUnreadByUser(Long userId) {
        String sql = "SELECT * FROM notifications "
                + "WHERE user_id = ? AND read_at IS NULL "
                + "ORDER BY notification_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Notification> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean markRead(Long notificationId) {
        String sql = "UPDATE notifications "
                + "SET read_at = now() "
                + "WHERE notification_id = ? AND read_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, notificationId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public int markAllRead(Long userId) {
        String sql = "UPDATE notifications "
                + "SET read_at = now() "
                + "WHERE user_id = ? AND read_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userId);

            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one notification from the current row of the result. */
    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getObject("notification_id", Long.class));
        notification.setUserId(rs.getObject("user_id", Long.class));
        notification.setMessage(rs.getString("message"));
        notification.setLink(rs.getString("link"));
        notification.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        notification.setReadAt(rs.getObject("read_at", OffsetDateTime.class));
        return notification;
    }
}
