package com.optiserve.task.entity;

import com.optiserve.common.enums.Priority;

import java.time.OffsetDateTime;

/** One row of the tasks table. */
public class Task {

    private Long taskId;
    private String taskCode;
    private Long templateId;
    private Priority priority;
    private TaskSource source;
    private String sourceRef;
    private Integer roomNo;
    private Short floorNo;
    private String description;
    private Long assignedEmployeeId;
    private Long createdBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime dueAt;
    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
    private String completionRemarks;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskCode() {
        return taskCode;
    }

    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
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

    public TaskSource getSource() {
        return source;
    }

    public void setSource(TaskSource source) {
        this.source = source;
    }

    public String getSourceRef() {
        return sourceRef;
    }

    public void setSourceRef(String sourceRef) {
        this.sourceRef = sourceRef;
    }

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public Short getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Short floorNo) {
        this.floorNo = floorNo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getAssignedEmployeeId() {
        return assignedEmployeeId;
    }

    public void setAssignedEmployeeId(Long assignedEmployeeId) {
        this.assignedEmployeeId = assignedEmployeeId;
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

    public OffsetDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(OffsetDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(OffsetDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public OffsetDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(OffsetDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getCompletionRemarks() {
        return completionRemarks;
    }

    public void setCompletionRemarks(String completionRemarks) {
        this.completionRemarks = completionRemarks;
    }

    public String toString() {
        return "Task{"
                + "taskId=" + taskId
                + ", taskCode=" + taskCode
                + ", templateId=" + templateId
                + ", priority=" + priority
                + ", source=" + source
                + ", sourceRef=" + sourceRef
                + ", roomNo=" + roomNo
                + ", floorNo=" + floorNo
                + ", description=" + description
                + ", assignedEmployeeId=" + assignedEmployeeId
                + ", createdBy=" + createdBy
                + ", createdAt=" + createdAt
                + ", dueAt=" + dueAt
                + ", startedAt=" + startedAt
                + ", completedAt=" + completedAt
                + ", completionRemarks=" + completionRemarks
                + "}";
    }
}
