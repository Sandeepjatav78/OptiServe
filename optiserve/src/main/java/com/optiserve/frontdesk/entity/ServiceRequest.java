package com.optiserve.frontdesk.entity;

import com.optiserve.common.enums.Priority;

import java.time.OffsetDateTime;

/** One row of the service_requests table. */
public class ServiceRequest {

    private Long requestId;
    private String requestCode;
    private Long bookingId;
    private Long templateId;
    private Priority priority;
    private String description;
    private Long taskId;
    private Long createdBy;
    private OffsetDateTime createdAt;

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String toString() {
        return "ServiceRequest{"
                + "requestId=" + requestId
                + ", requestCode=" + requestCode
                + ", bookingId=" + bookingId
                + ", templateId=" + templateId
                + ", priority=" + priority
                + ", description=" + description
                + ", taskId=" + taskId
                + ", createdBy=" + createdBy
                + ", createdAt=" + createdAt
                + "}";
    }
}
