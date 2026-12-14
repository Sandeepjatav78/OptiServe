package com.optiserve.task.entity;

import com.optiserve.common.enums.Priority;

import java.time.OffsetDateTime;

/** One row of the escalations table. */
public class Escalation {

    private Long escalationId;
    private Long taskId;
    private EscalationIssue issue;
    private String reason;
    private Priority oldPriority;
    private Priority newPriority;
    private Long fromEmployeeId;
    private Long toEmployeeId;
    private Long escalatedBy;
    private OffsetDateTime escalatedAt;

    public Long getEscalationId() {
        return escalationId;
    }

    public void setEscalationId(Long escalationId) {
        this.escalationId = escalationId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public EscalationIssue getIssue() {
        return issue;
    }

    public void setIssue(EscalationIssue issue) {
        this.issue = issue;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Priority getOldPriority() {
        return oldPriority;
    }

    public void setOldPriority(Priority oldPriority) {
        this.oldPriority = oldPriority;
    }

    public Priority getNewPriority() {
        return newPriority;
    }

    public void setNewPriority(Priority newPriority) {
        this.newPriority = newPriority;
    }

    public Long getFromEmployeeId() {
        return fromEmployeeId;
    }

    public void setFromEmployeeId(Long fromEmployeeId) {
        this.fromEmployeeId = fromEmployeeId;
    }

    public Long getToEmployeeId() {
        return toEmployeeId;
    }

    public void setToEmployeeId(Long toEmployeeId) {
        this.toEmployeeId = toEmployeeId;
    }

    public Long getEscalatedBy() {
        return escalatedBy;
    }

    public void setEscalatedBy(Long escalatedBy) {
        this.escalatedBy = escalatedBy;
    }

    public OffsetDateTime getEscalatedAt() {
        return escalatedAt;
    }

    public void setEscalatedAt(OffsetDateTime escalatedAt) {
        this.escalatedAt = escalatedAt;
    }

    public String toString() {
        return "Escalation{"
                + "escalationId=" + escalationId
                + ", taskId=" + taskId
                + ", issue=" + issue
                + ", reason=" + reason
                + ", oldPriority=" + oldPriority
                + ", newPriority=" + newPriority
                + ", fromEmployeeId=" + fromEmployeeId
                + ", toEmployeeId=" + toEmployeeId
                + ", escalatedBy=" + escalatedBy
                + ", escalatedAt=" + escalatedAt
                + "}";
    }
}
