package com.optiserve.engine.bo;

import com.optiserve.staff.entity.Employee;
import com.optiserve.task.entity.Task;

import java.util.Optional;

/** The auto-assignment engine: picks the best employee for a task. */
public interface AssignmentBO {

    /**
     * Scores every employee for the task (nothing is saved).
     * Used to show "why this employee" or "why nobody" in the console.
     */
    EngineResult evaluate(Task task);

    /**
     * Runs the engine and gives the task to the best employee.
     * Saves the assignment (type AUTO, active mode) and its five scores.
     * Returns nothing when no employee is eligible: the task then waits.
     */
    Optional<EngineResult.Candidate> autoAssign(Task task);

    /** Emergency override by a manager: the employee is chosen by hand and a reason is required. */
    void assignManually(Task task, Employee employee, String reason, Long assignedBy);
}
