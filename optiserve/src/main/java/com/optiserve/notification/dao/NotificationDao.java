package com.optiserve.notification.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.notification.entity.Notification;

import java.util.List;

/**
 * Database operations for the notifications table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface NotificationDao extends CrudDao<Notification, Long> {

    /** Find by user. */
    List<Notification> findByUser(Long userId);

    /** Unread of a user. */
    List<Notification> findUnreadByUser(Long userId);

    /** Mark as read. */
    boolean markRead(Long notificationId);

    /** Mark all of a user as read. */
    int markAllRead(Long userId);
}
