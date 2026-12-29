package com.optiserve.task.bo;

import com.optiserve.common.enums.Priority;
import com.optiserve.task.entity.Escalation;
import com.optiserve.task.entity.EscalationIssue;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;

/** Business rules of a task: create it, assign it, start it, complete it. Every step is written to the task history. */
public interface TaskBO {

    /**
     * Creates a task for a room, with a due time from the template's duration, and tries to assign an employee.
     *
     * @param priority null means: use the default priority of the template
     * @param createdBy the user id, or null when the system creates the task
     * @throws com.optiserve.common.exception.BusinessRuleException if the template or the room does not exist
     */
    Task createTask(Long templateId, TaskSource source, String sourceRef, Integer roomNo, String description, Priority priority, Long createdBy);

    /** Same as createTask, for work on a whole floor (for example a stock delivery). Floors are 1 to 5. */
    Task createFloorTask(Long templateId, TaskSource source, String sourceRef, Short floorNo, String description, Priority priority, Long createdBy);

    /**
     * Emergency override by the Staff Manager: a person chooses the employee, for a Pending task or to replace the current employee before the work starts.
     *
     * @param reason why the engine's choice is not used (required)
     * @throws com.optiserve.common.exception.BusinessRuleException if the task is started or completed,
     *         the employee is unknown or not active, or the reason is empty
     */
    Task assign(Long taskId, Long employeeId, String reason, Long userId);

    /** The employee starts the work. Only a task with an employee that is not started yet can be started. */
    Task start(Long taskId, Long userId);

    /**
     * Finishes a started task. After the check-out cleaning or a maintenance repair
     * the room moves to Inspection Pending.
     */
    Task complete(Long taskId, String remarks, Long userId);

    /**
     * Escalates an open task. The old priority and the current employee are taken from the task,
     * the priority can only go up, the current employee is taken off the task and the engine
     * runs again without everyone who was taken off this task before.
     *
     * @param newPriority null keeps the current priority
     * @return the saved escalation; toEmployeeId is null when nobody is free (the task waits)
     */
    Escalation escalate(Long taskId, EscalationIssue issue, String reason, Priority newPriority, Long userId);

    /**
     * Runs the engine for every open task without an employee (the waiting queue),
     * the most urgent first. Returns how many tasks got an employee.
     */
    int runWaitingQueue();
}
