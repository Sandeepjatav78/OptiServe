package com.optiserve.console.menu;

import com.optiserve.auth.bo.Session;
import com.optiserve.auth.dao.UserDao;
import com.optiserve.auth.entity.User;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.notification.dao.NotificationDao;
import com.optiserve.notification.entity.Notification;

import java.util.List;

/**
 * Notifications of the logged-in user only.
 * A user sees, and can mark as read, only the notifications sent to their own user id.
 */
public class NotificationMenu {

    private final NotificationDao notificationDao;
    private final UserDao userDao;

    public NotificationMenu(NotificationDao notificationDao, UserDao userDao) {
        this.notificationDao = notificationDao;
        this.userDao = userDao;
    }

    public void notificationMenu(Session session) {
        new Menu("Notifications of " + session.fullName() + " (user id " + session.userId() + ")")
                .add("My notifications", () -> printNotifications(notificationDao.findByUser(session.userId())))
                .add("My unread notifications", () -> printNotifications(notificationDao.findUnreadByUser(session.userId())))
                .add("Mark one as read", () -> markOneRead(session))
                .add("Mark all mine as read", () -> MenuSupport.showCount(notificationDao.markAllRead(session.userId())))
                .add("Send a notification to a user", this::send)
                .show();
    }

    /** Only the owner can mark a notification as read. */
    private void markOneRead(Session session) {
        Long id = ConsoleInput.readLong("notification id", true, null);
        Notification notification = notificationDao.findById(id).orElse(null);
        if (notification == null || !session.userId().equals(notification.getUserId())) {
            System.out.println("You have no notification with id " + id + ".");
            return;
        }
        MenuSupport.showChanged(notificationDao.markRead(id));
    }

    private void send() {
        System.out.println("\nUsers:");
        TablePrinter.print(
                new String[] {"user_id", "username", "full_name", "role"},
                userDao.findAll(),
                u -> new Object[] {u.getUserId(), u.getUsername(), u.getFullName(), u.getRole()});
        Long userId = ConsoleInput.readLong("send to user id", true, null);
        User to = userDao.findById(userId).orElse(null);
        if (to == null) {
            System.out.println("There is no user with id " + userId + ".");
            return;
        }
        Notification row = new Notification();
        row.setUserId(userId);
        row.setMessage(ConsoleInput.readString("message", true, null));
        row.setLink(ConsoleInput.readString("link", false, null));
        notificationDao.insert(row);
        System.out.println("Sent to " + to.getFullName() + ". Only " + to.getUsername() + " can see it.");
    }

    private void printNotifications(List<Notification> rows) {
        TablePrinter.print(
                new String[] {"notification_id", "message", "link", "created_at", "read_at"},
                rows,
                r -> new Object[] {r.getNotificationId(), r.getMessage(), r.getLink(), r.getCreatedAt(), r.getReadAt()});
    }
}
