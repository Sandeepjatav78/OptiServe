package com.optiserve.console.menu;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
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

import java.util.List;

/** Console menu for the Task tables. */
public class TaskMenu {

    private final TaskTemplateDao taskTemplateDao;
    private final TemplateSkillDao templateSkillDao;
    private final TaskDao taskDao;
    private final TaskHistoryDao taskHistoryDao;
    private final EscalationDao escalationDao;

    public TaskMenu(TaskTemplateDao taskTemplateDao, TemplateSkillDao templateSkillDao, TaskDao taskDao, TaskHistoryDao taskHistoryDao, EscalationDao escalationDao) {
        this.taskTemplateDao = taskTemplateDao;
        this.templateSkillDao = templateSkillDao;
        this.taskDao = taskDao;
        this.taskHistoryDao = taskHistoryDao;
        this.escalationDao = escalationDao;
    }

    public void show() {
        new Menu("Task")
                .add("Task Templates", this::taskTemplateMenu)
                .add("Template Skills", this::templateSkillMenu)
                .add("Tasks", this::taskMenu)
                .add("Task History", this::taskHistoryMenu)
                .add("Escalations", this::escalationMenu)
                .show();
    }

    private void taskTemplateMenu() {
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

    private void templateSkillMenu() {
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

    private void taskMenu() {
        CrudMenu.create("Tasks", taskDao, this::printTasks,
                        () -> ConsoleInput.readLong("task id", true, null),
                        Task::new, this::readTask)
                .add("Find by task code", () -> MenuSupport.showOne(taskDao.findByTaskCode(ConsoleInput.readString("task code", true, null)), this::printTasks))
                .add("Find by employee", () -> printTasks(taskDao.findByEmployee(ConsoleInput.readLong("employee id", true, null))))
                .add("Open tasks", () -> printTasks(taskDao.findOpen()))
                .add("Overdue tasks", () -> printTasks(taskDao.findOverdue()))
                .add("Assign employee", () -> MenuSupport.showChanged(taskDao.assignEmployee(ConsoleInput.readLong("task id", true, null), ConsoleInput.readLong("employee id", true, null))))
                .add("Start task", () -> MenuSupport.showChanged(taskDao.markStarted(ConsoleInput.readLong("task id", true, null))))
                .add("Complete task", () -> MenuSupport.showChanged(taskDao.markCompleted(ConsoleInput.readLong("task id", true, null), ConsoleInput.readString("remarks", false, null))))
                .add("Change priority", () -> MenuSupport.showChanged(taskDao.updatePriority(ConsoleInput.readLong("task id", true, null), ConsoleInput.readEnum("priority", true, null, Priority.class))))
                .show();
    }

    private Task readTask(Task row) {
        row.setTemplateId(ConsoleInput.readLong("template id", true, row.getTemplateId()));
        row.setPriority(ConsoleInput.readEnum("priority", true, row.getPriority(), Priority.class));
        row.setSource(ConsoleInput.readEnum("source", true, row.getSource(), TaskSource.class));
        row.setSourceRef(ConsoleInput.readString("source ref", false, row.getSourceRef()));
        row.setRoomNo(ConsoleInput.readInt("room no", false, row.getRoomNo()));
        row.setFloorNo(ConsoleInput.readShort("floor no", false, row.getFloorNo()));
        row.setDescription(ConsoleInput.readString("description", false, row.getDescription()));
        row.setAssignedEmployeeId(ConsoleInput.readLong("assigned employee id", false, row.getAssignedEmployeeId()));
        row.setCreatedBy(ConsoleInput.readLong("created by", false, row.getCreatedBy()));
        row.setDueAt(ConsoleInput.readTimestamp("due at", true, row.getDueAt()));
        if (row.getTaskId() != null) {
            row.setStartedAt(ConsoleInput.readTimestamp("started at", false, row.getStartedAt()));
        }
        if (row.getTaskId() != null) {
            row.setCompletedAt(ConsoleInput.readTimestamp("completed at", false, row.getCompletedAt()));
        }
        if (row.getTaskId() != null) {
            row.setCompletionRemarks(ConsoleInput.readString("completion remarks", false, row.getCompletionRemarks()));
        }
        return row;
    }

    private void printTasks(List<Task> rows) {
        TablePrinter.print(
                new String[] {"task_id", "task_code", "template_id", "priority", "source", "source_ref", "room_no", "floor_no", "description", "assigned_employee_id", "created_by", "created_at", "due_at", "started_at", "completed_at", "completion_remarks"},
                rows,
                r -> new Object[] {r.getTaskId(), r.getTaskCode(), r.getTemplateId(), r.getPriority(), r.getSource(), r.getSourceRef(), r.getRoomNo(), r.getFloorNo(), r.getDescription(), r.getAssignedEmployeeId(), r.getCreatedBy(), r.getCreatedAt(), r.getDueAt(), r.getStartedAt(), r.getCompletedAt(), r.getCompletionRemarks()});
    }

    private void taskHistoryMenu() {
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

    private void escalationMenu() {
        CrudMenu.create("Escalations", escalationDao, this::printEscalations,
                        () -> ConsoleInput.readLong("escalation id", true, null),
                        Escalation::new, this::readEscalation)
                .add("Find by task", () -> printEscalations(escalationDao.findByTask(ConsoleInput.readLong("task id", true, null))))
                .show();
    }

    private Escalation readEscalation(Escalation row) {
        row.setTaskId(ConsoleInput.readLong("task id", true, row.getTaskId()));
        row.setIssue(ConsoleInput.readEnum("issue", true, row.getIssue(), EscalationIssue.class));
        row.setReason(ConsoleInput.readString("reason", false, row.getReason()));
        row.setOldPriority(ConsoleInput.readEnum("old priority", true, row.getOldPriority(), Priority.class));
        row.setNewPriority(ConsoleInput.readEnum("new priority", true, row.getNewPriority(), Priority.class));
        row.setFromEmployeeId(ConsoleInput.readLong("from employee id", false, row.getFromEmployeeId()));
        row.setToEmployeeId(ConsoleInput.readLong("to employee id", false, row.getToEmployeeId()));
        row.setEscalatedBy(ConsoleInput.readLong("escalated by", false, row.getEscalatedBy()));
        return row;
    }

    private void printEscalations(List<Escalation> rows) {
        TablePrinter.print(
                new String[] {"escalation_id", "task_id", "issue", "reason", "old_priority", "new_priority", "from_employee_id", "to_employee_id", "escalated_by", "escalated_at"},
                rows,
                r -> new Object[] {r.getEscalationId(), r.getTaskId(), r.getIssue(), r.getReason(), r.getOldPriority(), r.getNewPriority(), r.getFromEmployeeId(), r.getToEmployeeId(), r.getEscalatedBy(), r.getEscalatedAt()});
    }
}
