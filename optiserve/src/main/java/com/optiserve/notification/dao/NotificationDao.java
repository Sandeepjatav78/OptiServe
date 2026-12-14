package com.optiserve.notification.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.notification.entity.Notification;

import java.util.List;

/** Database operations for the notifications table. */
public interface NotificationDao extends CrudDao<Notification, Long> {

    List<Notification> findByUser(Long userId);

    List<Notification> findUnreadByUser(Long userId);

    boolean markRead(Long notificationId);

    int markAllRead(Long userId);
}
