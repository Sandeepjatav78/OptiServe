package com.optiserve.controlroom.entity;

import com.optiserve.common.enums.Priority;

import java.time.OffsetDateTime;

/** One row of the maintenance_requests table. */
public class MaintenanceRequest {

    private Long requestId;
    private String requestCode;
    private Integer roomNo;
    private Long templateId;
    private Priority priority;
    private String description;
    private Long readingId;
    private Long inspectionId;
    private Long taskId;
    private Long raisedBy;
    private OffsetDateTime raisedAt;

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

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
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

    public Long getReadingId() {
        return readingId;
    }

    public void setReadingId(Long readingId) {
        this.readingId = readingId;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getRaisedBy() {
        return raisedBy;
    }

    public void setRaisedBy(Long raisedBy) {
        this.raisedBy = raisedBy;
    }

    public OffsetDateTime getRaisedAt() {
        return raisedAt;
    }

    public void setRaisedAt(OffsetDateTime raisedAt) {
        this.raisedAt = raisedAt;
    }

    public String toString() {
        return "MaintenanceRequest{"
                + "requestId=" + requestId
                + ", requestCode=" + requestCode
                + ", roomNo=" + roomNo
                + ", templateId=" + templateId
                + ", priority=" + priority
                + ", description=" + description
                + ", readingId=" + readingId
                + ", inspectionId=" + inspectionId
                + ", taskId=" + taskId
                + ", raisedBy=" + raisedBy
                + ", raisedAt=" + raisedAt
                + "}";
    }
}
