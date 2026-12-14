package com.optiserve.task.entity;

/** Allowed values, the same as the CHECK rule in the database. */
public enum TaskAction {
    CREATED,
    ASSIGNED,
    STARTED,
    COMPLETED,
    ESCALATED,
    REASSIGNED
}
