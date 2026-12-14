package com.optiserve.task.entity;

import java.time.OffsetDateTime;

/** One row of the task_history table. */
public class TaskHistory {

    private Long historyId;
    private Long taskId;
    private TaskAction action;
    private String note;
    private Long doneBy;
    private OffsetDateTime doneAt;

    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public TaskAction getAction() {
        return action;
    }

    public void setAction(TaskAction action) {
        this.action = action;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Long getDoneBy() {
        return doneBy;
    }

    public void setDoneBy(Long doneBy) {
        this.doneBy = doneBy;
    }

    public OffsetDateTime getDoneAt() {
        return doneAt;
    }

    public void setDoneAt(OffsetDateTime doneAt) {
        this.doneAt = doneAt;
    }

    public String toString() {
        return "TaskHistory{"
                + "historyId=" + historyId
                + ", taskId=" + taskId
                + ", action=" + action
                + ", note=" + note
                + ", doneBy=" + doneBy
                + ", doneAt=" + doneAt
                + "}";
    }
}
