package com.optiserve.console.menu;

import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.notification.dao.NotificationDao;
import com.optiserve.notification.entity.Notification;

import java.util.List;

/** Console menu for the Notification tables. */
public class NotificationMenu {

    private final NotificationDao notificationDao;

    public NotificationMenu(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    public void show() {
        new Menu("Notification")
                .add("Notifications", this::notificationMenu)
                .show();
    }

    private void notificationMenu() {
        CrudMenu.create("Notifications", notificationDao, this::printNotifications,
                        () -> ConsoleInput.readLong("notification id", true, null),
                        Notification::new, this::readNotification)
                .add("Find by user", () -> printNotifications(notificationDao.findByUser(ConsoleInput.readLong("user id", true, null))))
                .add("Unread of a user", () -> printNotifications(notificationDao.findUnreadByUser(ConsoleInput.readLong("user id", true, null))))
                .add("Mark as read", () -> MenuSupport.showChanged(notificationDao.markRead(ConsoleInput.readLong("notification id", true, null))))
                .add("Mark all of a user as read", () -> MenuSupport.showCount(notificationDao.markAllRead(ConsoleInput.readLong("user id", true, null))))
                .show();
    }

    private Notification readNotification(Notification row) {
        row.setUserId(ConsoleInput.readLong("user id", true, row.getUserId()));
        row.setMessage(ConsoleInput.readString("message", true, row.getMessage()));
        row.setLink(ConsoleInput.readString("link", false, row.getLink()));
        if (row.getNotificationId() != null) {
            row.setReadAt(ConsoleInput.readTimestamp("read at", false, row.getReadAt()));
        }
        return row;
    }

    private void printNotifications(List<Notification> rows) {
        TablePrinter.print(
                new String[] {"notification_id", "user_id", "message", "link", "created_at", "read_at"},
                rows,
                r -> new Object[] {r.getNotificationId(), r.getUserId(), r.getMessage(), r.getLink(), r.getCreatedAt(), r.getReadAt()});
    }
}
