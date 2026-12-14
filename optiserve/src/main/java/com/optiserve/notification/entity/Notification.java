package com.optiserve.notification.entity;

import java.time.OffsetDateTime;

/** One row of the notifications table. */
public class Notification {

    private Long notificationId;
    private Long userId;
    private String message;
    private String link;
    private OffsetDateTime createdAt;
    private OffsetDateTime readAt;

    public Long getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(OffsetDateTime readAt) {
        this.readAt = readAt;
    }

    public String toString() {
        return "Notification{"
                + "notificationId=" + notificationId
                + ", userId=" + userId
                + ", message=" + message
                + ", link=" + link
                + ", createdAt=" + createdAt
                + ", readAt=" + readAt
                + "}";
    }
}
