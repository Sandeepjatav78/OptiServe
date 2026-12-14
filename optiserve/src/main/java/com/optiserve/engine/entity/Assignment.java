package com.optiserve.engine.entity;

import java.time.OffsetDateTime;

/** One row of the assignments table. */
public class Assignment {

    private Long assignmentId;
    private Long taskId;
    private Long employeeId;
    private EngineMode mode;
    private AssignmentType type;
    private String overrideReason;
    private Long assignedBy;
    private OffsetDateTime assignedAt;

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public EngineMode getMode() {
        return mode;
    }

    public void setMode(EngineMode mode) {
        this.mode = mode;
    }

    public AssignmentType getType() {
        return type;
    }

    public void setType(AssignmentType type) {
        this.type = type;
    }

    public String getOverrideReason() {
        return overrideReason;
    }

    public void setOverrideReason(String overrideReason) {
        this.overrideReason = overrideReason;
    }

    public Long getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(Long assignedBy) {
        this.assignedBy = assignedBy;
    }

    public OffsetDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(OffsetDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public String toString() {
        return "Assignment{"
                + "assignmentId=" + assignmentId
                + ", taskId=" + taskId
                + ", employeeId=" + employeeId
                + ", mode=" + mode
                + ", type=" + type
                + ", overrideReason=" + overrideReason
                + ", assignedBy=" + assignedBy
                + ", assignedAt=" + assignedAt
                + "}";
    }
}
