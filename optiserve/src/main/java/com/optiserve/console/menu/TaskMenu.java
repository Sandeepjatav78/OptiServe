package com.optiserve.console.menu;

import com.optiserve.auth.bo.Session;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.engine.bo.AssignmentBO;
import com.optiserve.engine.bo.EngineResult;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.entity.Employee;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.EscalationDao;
import com.optiserve.task.dao.TaskDao;
import com.optiserve.task.dao.TaskHistoryDao;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.dao.TemplateSkillDao;
import com.optiserve.task.entity.Escalation;
import com.optiserve.task.entity.EscalationIssue;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskAction;
import com.optiserve.task.entity.TaskHistory;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;
import com.optiserve.task.entity.TemplateSkill;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Console menu for the Task tables. */
public class TaskMenu {

    private final TaskTemplateDao taskTemplateDao;
    private final TemplateSkillDao templateSkillDao;
    private final TaskDao taskDao;
    private final TaskHistoryDao taskHistoryDao;
    private final EscalationDao escalationDao;
    private final TaskBO taskBO;
    private final AssignmentBO assignmentBO;
    private final EmployeeDao employeeDao;

    public TaskMenu(TaskTemplateDao taskTemplateDao, TemplateSkillDao templateSkillDao, TaskDao taskDao, TaskHistoryDao taskHistoryDao,
                    EscalationDao escalationDao, TaskBO taskBO, AssignmentBO assignmentBO, EmployeeDao employeeDao) {
        this.taskTemplateDao = taskTemplateDao;
        this.templateSkillDao = templateSkillDao;
        this.taskDao = taskDao;
        this.taskHistoryDao = taskHistoryDao;
        this.escalationDao = escalationDao;
        this.taskBO = taskBO;
        this.assignmentBO = assignmentBO;
        this.employeeDao = employeeDao;
    }

    public void taskTemplateMenu() {
        CrudMenu.create("Task Templates", taskTemplateDao, this::printTaskTemplates,
                        () -> ConsoleInput.readLong("template id", true, null),
                        TaskTemplate::new, this::readTaskTemplate)
                .add("Find by category", () -> printTaskTemplates(taskTemplateDao.findByCategory(ConsoleInput.readEnum("category", true, null, TemplateCategory.class))))
                .show();
    }

    private TaskTemplate readTaskTemplate(TaskTemplate row) {
        row.setName(ConsoleInput.readString("name", true, row.getName()));
        row.setCategory(ConsoleInput.readEnum("category", true, row.getCategory(), TemplateCategory.class));
        row.setDurationMin(ConsoleInput.readInt("duration min", true, row.getDurationMin()));
        row.setDefaultPriority(ConsoleInput.readEnum("default priority", true, row.getDefaultPriority(), Priority.class));
        row.setDescription(ConsoleInput.readString("description", false, row.getDescription()));
        row.setIsSystem(ConsoleInput.readBoolean("is system", false, row.getIsSystem()));
        row.setUpdatedBy(ConsoleInput.readLong("updated by", false, row.getUpdatedBy()));
        return row;
    }

    private void printTaskTemplates(List<TaskTemplate> rows) {
        TablePrinter.print(
                new String[] {"template_id", "name", "category", "duration_min", "default_priority", "description", "is_system", "updated_by", "updated_at"},
                rows,
                r -> new Object[] {r.getTemplateId(), r.getName(), r.getCategory(), r.getDurationMin(), r.getDefaultPriority(), r.getDescription(), r.getIsSystem(), r.getUpdatedBy(), r.getUpdatedAt()});
    }

    public void templateSkillMenu() {
        new Menu("Template Skills")
                .add("List all", () -> printTemplateSkills(templateSkillDao.findAll()))
                .add("Find by id", () -> MenuSupport.showOne(templateSkillDao.findById(
                        ConsoleInput.readLong("template id", true, null),
                        ConsoleInput.readLong("skill id", true, null)), this::printTemplateSkills))
                .add("Add", () -> printTemplateSkills(List.of(templateSkillDao.insert(readTemplateSkill(new TemplateSkill(), true)))))
                .add("Update", this::updateTemplateSkill)
                .add("Delete", () -> MenuSupport.showChanged(templateSkillDao.deleteById(
                        ConsoleInput.readLong("template id", true, null),
                        ConsoleInput.readLong("skill id", true, null))))
                .add("Count", () -> MenuSupport.showCount(templateSkillDao.count()))
                .add("Find by template", () -> printTemplateSkills(templateSkillDao.findByTemplate(ConsoleInput.readLong("template id", true, null))))
                .show();
    }

    private void updateTemplateSkill() {
        MenuSupport.showChanged(templateSkillDao.update(
                ConsoleInput.readLong("template id", true, null),
                ConsoleInput.readLong("current skill id", true, null),
                ConsoleInput.readLong("new skill id", true, null)));
    }

    private TemplateSkill readTemplateSkill(TemplateSkill row, boolean isNew) {
        if (isNew) {
            row.setTemplateId(ConsoleInput.readLong("template id", true, row.getTemplateId()));
        }
        if (isNew) {
            row.setSkillId(ConsoleInput.readLong("skill id", true, row.getSkillId()));
        }
        return row;
    }

    private void printTemplateSkills(List<TemplateSkill> rows) {
        TablePrinter.print(
                new String[] {"template_id", "skill_id"},
                rows,
                r -> new Object[] {r.getTemplateId(), r.getSkillId()});
    }

    /** Floor Supervisor: the engine assigns every task, nobody picks the employee here. */
    public void taskMenu(Session session) {
        new Menu("Tasks")
                .add("New task for a room", () -> newTask(session))
                .add("Start task", () -> showTask(taskBO.start(ConsoleInput.readLong("task id", true, null), session.userId())))
                .add("Complete task", () -> showTask(taskBO.complete(
                        ConsoleInput.readLong("task id", true, null),
                        ConsoleInput.readString("remarks", false, null),
                        session.userId())))
                .add("Open tasks", () -> printTasks(taskDao.findOpen()))
                .add("Waiting tasks (no employee yet)", this::printWaiting)
                .add("Overdue tasks", () -> printTasks(taskDao.findOverdue()))
                .add("List all", () -> printTasks(taskDao.findAll()))
                .add("Find by task code", () -> MenuSupport.showOne(taskDao.findByTaskCode(ConsoleInput.readString("task code", true, null)), this::printTasks))
                .add("Find by employee", () -> printTasks(taskDao.findByEmployee(ConsoleInput.readLong("employee id", true, null))))
                .add("History of a task", () -> printTaskHistory(taskHistoryDao.findByTask(ConsoleInput.readLong("task id", true, null))))
                .add("Run the engine for waiting tasks", this::runQueue)
                .add("Engine scores for a task (why this employee / why nobody)", this::explain)
                .show();
    }

    /** Staff Manager only: give a task to a chosen employee in an emergency. A reason is required. */
    public void overrideMenu(Session session) {
        new Menu("Emergency override")
                .add("Waiting tasks (no employee yet)", this::printWaiting)
                .add("Open tasks", () -> printTasks(taskDao.findOpen()))
                .add("Engine scores for a task", this::explain)
                .add("Override: give a task to an employee", () -> showTask(taskBO.assign(
                        ConsoleInput.readLong("task id", true, null),
                        ConsoleInput.readLong("employee id", true, null),
                        ConsoleInput.readString("reason (required)", true, null),
                        session.userId())))
                .show();
    }

    private void newTask(Session session) {
        System.out.println("\nTask templates:");
        printTemplateChoices();
        Long templateId = ConsoleInput.readLong("template id (from the list above)", true, null);
        Integer roomNo = ConsoleInput.readInt("room no", true, null);
        Priority priority = ConsoleInput.readEnum("priority (empty = default of the template)", false, null, Priority.class);
        String description = ConsoleInput.readString("description", false, null);

        Task task = taskBO.createTask(templateId, TaskSource.MANUAL, null, roomNo, description, priority, session.userId());
        showTask(task);
        tellEngineResult(task);
    }

    /** After a task is created: who got it and why, or why it waits. */
    private void tellEngineResult(Task task) {
        if (task.getAssignedEmployeeId() != null) {
            String name = employeeDao.findById(task.getAssignedEmployeeId()).map(Employee::getFullName).orElse("?");
            System.out.println("Engine: " + task.getTaskCode() + " auto-assigned to " + name
                    + " (employee id " + task.getAssignedEmployeeId() + ").");
        } else {
            EngineResult result = assignmentBO.evaluate(task);
            System.out.println("Engine: " + task.getTaskCode() + " is WAITING. " + result.whyNone() + ".");
            System.out.println("        It is assigned automatically when an employee becomes free"
                    + " (option 'Run the engine for waiting tasks').");
        }
    }

    private void runQueue() {
        int assigned = taskBO.runWaitingQueue();
        System.out.println("Engine ran for the waiting tasks: " + assigned + " task(s) got an employee.");
        printWaiting();
    }

    private void printWaiting() {
        List<Task> waiting = new java.util.ArrayList<>();
        for (Task t : taskDao.findOpen()) {
            if (t.getAssignedEmployeeId() == null) {
                waiting.add(t);
            }
        }
        System.out.println("Waiting tasks: " + waiting.size());
        if (!waiting.isEmpty()) {
            printTasks(waiting);
        }
    }

    /** Shows the five scores of every eligible employee and the reason for everyone else. */
    private void explain() {
        Long taskId = ConsoleInput.readLong("task id", true, null);
        Task task = taskDao.findById(taskId).orElse(null);
        if (task == null) {
            MenuSupport.notFound();
            return;
        }
        EngineResult result = assignmentBO.evaluate(task);
        System.out.println("\nMode " + result.mode() + "  weights: skill " + result.weights().getSkillPct()
                + "%, floor " + result.weights().getFloorProximityPct()
                + "%, workload " + result.weights().getPendingWorkloadPct()
                + "%, shift buffer " + result.weights().getShiftBufferPct()
                + "%, room priority " + result.weights().getRoomPriorityPct() + "%");
        System.out.println("Eligible employees (best first):");
        TablePrinter.print(
                new String[] {"employee_id", "name", "skill", "skill_score", "floor", "workload", "buffer", "room_priority", "TOTAL", "open_tasks", "buffer_min"},
                result.ranked(),
                c -> new Object[] {c.employee().getEmployeeId(), c.employee().getFullName(), c.skillMatch(), c.skillScore(),
                        c.floorProximityScore(), c.pendingWorkloadScore(), c.shiftBufferScore(), c.roomPriorityScore(),
                        c.total(), c.openTasks(), c.bufferMinutes()});
        System.out.println("Not eligible:");
        TablePrinter.print(
                new String[] {"employee_id", "name", "reason"},
                result.excluded(),
                e -> new Object[] {e.employee().getEmployeeId(), e.employee().getFullName(), e.reason()});
        if (!result.hasCandidate()) {
            System.out.println(result.whyNone() + ".");
        }
    }

    private void printTemplateChoices() {
        TablePrinter.print(
                new String[] {"template_id", "name", "category", "duration_min", "default_priority"},
                taskTemplateDao.findAll(),
                r -> new Object[] {r.getTemplateId(), r.getName(), r.getCategory(), r.getDurationMin(), r.getDefaultPriority()});
    }

    private void showTask(Task task) {
        printTasks(List.of(task));
    }

    /** Status is worked out from the columns, the same way as the comment in the schema says. */
    private static String status(Task t) {
        if (t.getCompletedAt() != null) {
            return "Completed";
        }
        if (t.getAssignedEmployeeId() == null) {
            return "Waiting";
        }
        if (t.getDueAt() != null && t.getDueAt().isBefore(java.time.OffsetDateTime.now())) {
            return "Overdue";
        }
        return t.getStartedAt() != null ? "In Progress" : "Assigned";
    }

    private void printTasks(List<Task> rows) {
        Map<Long, String> templateNames = new HashMap<>();
        for (TaskTemplate template : taskTemplateDao.findAll()) {
            templateNames.put(template.getTemplateId(), template.getName());
        }
        Map<Long, String> employeeNames = new HashMap<>();
        for (Employee employee : employeeDao.findAll()) {
            employeeNames.put(employee.getEmployeeId(), employee.getFullName());
        }
        TablePrinter.print(
                new String[] {"task_id", "task_code", "template", "priority", "source", "source_ref", "room_no", "floor_no", "status", "assigned_to", "due_at", "description"},
                rows,
                r -> new Object[] {r.getTaskId(), r.getTaskCode(), templateNames.get(r.getTemplateId()), r.getPriority(), r.getSource(), r.getSourceRef(),
                        r.getRoomNo(), r.getFloorNo(), status(r),
                        r.getAssignedEmployeeId() == null ? null : r.getAssignedEmployeeId() + " " + employeeNames.getOrDefault(r.getAssignedEmployeeId(), ""),
                        r.getDueAt(), r.getDescription()});
    }

    public void taskHistoryMenu() {
        CrudMenu.create("Task History", taskHistoryDao, this::printTaskHistory,
                        () -> ConsoleInput.readLong("history id", true, null),
                        TaskHistory::new, this::readTaskHistory)
                .add("Find by task", () -> printTaskHistory(taskHistoryDao.findByTask(ConsoleInput.readLong("task id", true, null))))
                .show();
    }

    private TaskHistory readTaskHistory(TaskHistory row) {
        row.setTaskId(ConsoleInput.readLong("task id", true, row.getTaskId()));
        row.setAction(ConsoleInput.readEnum("action", true, row.getAction(), TaskAction.class));
        row.setNote(ConsoleInput.readString("note", false, row.getNote()));
        row.setDoneBy(ConsoleInput.readLong("done by", false, row.getDoneBy()));
        return row;
    }

    private void printTaskHistory(List<TaskHistory> rows) {
        TablePrinter.print(
                new String[] {"history_id", "task_id", "action", "note", "done_by", "done_at"},
                rows,
                r -> new Object[] {r.getHistoryId(), r.getTaskId(), r.getAction(), r.getNote(), r.getDoneBy(), r.getDoneAt()});
    }

    /** Floor Supervisor: escalate a task. Old priority, from-employee and escalated-by are filled by the system. */
    public void escalationMenu(Session session) {
        new Menu("Escalations")
                .add("Escalate a task", () -> escalate(session))
                .add("List all", () -> printEscalations(escalationDao.findAll()))
                .add("Find by task", () -> printEscalations(escalationDao.findByTask(ConsoleInput.readLong("task id", true, null))))
                .show();
    }

    private void escalate(Session session) {
        System.out.println("\nOpen tasks:");
        printTasks(taskDao.findOpen());
        Long taskId = ConsoleInput.readLong("task id", true, null);
        Task task = taskDao.findById(taskId).orElse(null);
        if (task == null) {
            MenuSupport.notFound();
            return;
        }
        System.out.println("  current priority: " + task.getPriority());
        EscalationIssue issue = ConsoleInput.readEnum("issue", true, null, EscalationIssue.class);
        String reason = ConsoleInput.readString("reason", true, null);
        Priority newPriority = ConsoleInput.readEnum("new priority (empty = keep " + task.getPriority() + ")", false, null, Priority.class);

        Escalation saved = taskBO.escalate(taskId, issue, reason, newPriority, session.userId());
        printEscalations(List.of(saved));
        if (saved.getToEmployeeId() != null) {
            String name = employeeDao.findById(saved.getToEmployeeId()).map(Employee::getFullName).orElse("?");
            System.out.println("Engine: re-assigned to " + name + " (employee id " + saved.getToEmployeeId() + ").");
        } else {
            Task waiting = taskDao.findById(taskId).orElse(task);
            System.out.println("Engine: nobody else is free, the task is WAITING. " + assignmentBO.evaluate(waiting).whyNone() + ".");
        }
    }

    private void printEscalations(List<Escalation> rows) {
        TablePrinter.print(
                new String[] {"escalation_id", "task_id", "issue", "reason", "old_priority", "new_priority", "from_employee_id", "to_employee_id", "escalated_by", "escalated_at"},
                rows,
                r -> new Object[] {r.getEscalationId(), r.getTaskId(), r.getIssue(), r.getReason(), r.getOldPriority(), r.getNewPriority(), r.getFromEmployeeId(), r.getToEmployeeId(), r.getEscalatedBy(), r.getEscalatedAt()});
    }
}
