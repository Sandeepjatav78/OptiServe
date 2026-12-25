package com.optiserve.engine.bo;

import com.optiserve.staff.entity.Employee;
import com.optiserve.task.entity.Task;

import java.util.Optional;

/** Puts employees on tasks, by the engine or by hand. This is the simple version of the assignment engine. */
public interface AssignmentBO {

    /**
     * Picks the best employee for the task and saves the choice (task + assignments table).
     * Rules: the employee is active, has every skill the task template needs, and has the fewest open tasks.
     *
     * @return the chosen employee, or empty if nobody fits (the task then stays Pending)
     */
    Optional<Employee> autoAssign(Task task);

    /** A person chooses the employee. It is saved as an OVERRIDE, which always needs a reason. */
    void assignManually(Task task, Employee employee, String reason, Long assignedBy);
}
