package com.optiserve.task.bo.impl;

import com.optiserve.common.db.Transaction;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.engine.bo.AssignmentBO;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.entity.Employee;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.TaskDao;
import com.optiserve.task.dao.TaskHistoryDao;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskAction;
import com.optiserve.task.entity.TaskHistory;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;

import java.time.OffsetDateTime;

/** Task life: created (and assigned) -> started -> completed. */
public class TaskBOImpl implements TaskBO {

    private static final short FIRST_FLOOR = 1;
    private static final short LAST_FLOOR = 5;

    private final Transaction transaction;
    private final TaskDao taskDao;
    private final TaskTemplateDao taskTemplateDao;
    private final TaskHistoryDao taskHistoryDao;
    private final RoomDao roomDao;
    private final EmployeeDao employeeDao;
    private final AssignmentBO assignmentBO;

    public TaskBOImpl(Transaction transaction, TaskDao taskDao, TaskTemplateDao taskTemplateDao,
                      TaskHistoryDao taskHistoryDao, RoomDao roomDao, EmployeeDao employeeDao, AssignmentBO assignmentBO) {
        this.transaction = transaction;
        this.taskDao = taskDao;
        this.taskTemplateDao = taskTemplateDao;
        this.taskHistoryDao = taskHistoryDao;
        this.roomDao = roomDao;
        this.employeeDao = employeeDao;
        this.assignmentBO = assignmentBO;
    }

    public Task createTask(Long templateId, TaskSource source, String sourceRef, Integer roomNo,
                           String description, Priority priority, Long createdBy) {
        if (roomDao.findById(roomNo).isEmpty()) {
            throw new BusinessRuleException("Room " + roomNo + " does not exist");
        }
        return create(templateId, source, sourceRef, roomNo, null, description, priority, createdBy);
    }

    public Task createFloorTask(Long templateId, TaskSource source, String sourceRef, Short floorNo,
                                String description, Priority priority, Long createdBy) {
        if (floorNo == null || floorNo < FIRST_FLOOR || floorNo > LAST_FLOOR) {
            throw new BusinessRuleException("Floor must be between " + FIRST_FLOOR + " and " + LAST_FLOOR);
        }
        return create(templateId, source, sourceRef, null, floorNo, description, priority, createdBy);
    }

    /** A task belongs to a room or to a floor, never to both. */
    private Task create(Long templateId, TaskSource source, String sourceRef, Integer roomNo, Short floorNo,
                        String description, Priority priority, Long createdBy) {
        TaskTemplate template = taskTemplateDao.findById(templateId)
                .orElseThrow(() -> new BusinessRuleException("Task template " + templateId + " does not exist"));

        return transaction.call(() -> {
            Task task = new Task();
            task.setTemplateId(templateId);
            task.setPriority(priority != null ? priority : template.getDefaultPriority());
            task.setSource(source);
            task.setSourceRef(sourceRef);
            task.setRoomNo(roomNo);
            task.setFloorNo(floorNo);
            task.setDescription(description);
            task.setCreatedBy(createdBy);
            task.setDueAt(OffsetDateTime.now().plusMinutes(template.getDurationMin()));
            Task saved = taskDao.insert(task);

            addHistory(saved, TaskAction.CREATED, description, createdBy);

            assignmentBO.autoAssign(saved).ifPresent(employee ->
                    addHistory(saved, TaskAction.ASSIGNED, "Assigned to " + employee.getFullName(), null));

            return reload(saved.getTaskId());
        });
    }

    public Task assign(Long taskId, Long employeeId, String reason, Long userId) {
        Task task = reload(taskId);
        if (task.getStartedAt() != null) {
            throw new BusinessRuleException("Task " + task.getTaskCode() + " is already started or completed, so it cannot be assigned again");
        }
        Employee employee = employeeDao.findById(employeeId)
                .orElseThrow(() -> new BusinessRuleException("Employee " + employeeId + " does not exist"));
        if (!Boolean.TRUE.equals(employee.getIsActive())) {
            throw new BusinessRuleException(employee.getFullName() + " is not active");
        }
        if (reason == null || reason.isBlank()) {
            throw new BusinessRuleException("A reason is required when you choose the employee yourself");
        }

        return transaction.call(() -> {
            assignmentBO.assignManually(task, employee, reason, userId);
            boolean hadEmployee = task.getAssignedEmployeeId() != null;
            addHistory(task, hadEmployee ? TaskAction.REASSIGNED : TaskAction.ASSIGNED,
                    "Assigned to " + employee.getFullName() + ". Reason: " + reason, userId);
            return reload(taskId);
        });
    }

    public Task start(Long taskId, Long userId) {
        Task task = reload(taskId);
        if (task.getCompletedAt() != null) {
            throw new BusinessRuleException("Task " + task.getTaskCode() + " is already completed");
        }
        if (task.getStartedAt() != null) {
            throw new BusinessRuleException("Task " + task.getTaskCode() + " is already started");
        }
        if (task.getAssignedEmployeeId() == null) {
            throw new BusinessRuleException("Task " + task.getTaskCode() + " has no employee yet, so it cannot be started");
        }

        return transaction.call(() -> {
            taskDao.markStarted(taskId);
            addHistory(task, TaskAction.STARTED, null, userId);
            return reload(taskId);
        });
    }

    public Task complete(Long taskId, String remarks, Long userId) {
        Task task = reload(taskId);
        if (task.getCompletedAt() != null) {
            throw new BusinessRuleException("Task " + task.getTaskCode() + " is already completed");
        }
        if (task.getStartedAt() == null) {
            throw new BusinessRuleException("Task " + task.getTaskCode() + " is not started yet. Start it first");
        }

        return transaction.call(() -> {
            taskDao.markCompleted(taskId, remarks);
            addHistory(task, TaskAction.COMPLETED, remarks, userId);
            roomWaitsForInspectionAfter(task);
            return reload(taskId);
        });
    }

    /** After the cleaning of a check-out or after a repair, the supervisor still has to inspect the room. */
    private void roomWaitsForInspectionAfter(Task task) {
        if (task.getRoomNo() == null) {
            return;
        }
        Room room = roomDao.findById(task.getRoomNo()).orElse(null);
        if (room == null) {
            return;
        }
        boolean cleaned = task.getSource() == TaskSource.CHECK_OUT && room.getStatus() == RoomStatus.CLEANING;
        boolean repaired = task.getSource() == TaskSource.MAINTENANCE && room.getStatus() == RoomStatus.MAINTENANCE;
        if (cleaned || repaired) {
            roomDao.updateStatus(room.getRoomNo(), RoomStatus.INSPECTION_PENDING);
        }
    }

    private Task reload(Long taskId) {
        return taskDao.findById(taskId)
                .orElseThrow(() -> new BusinessRuleException("Task " + taskId + " does not exist"));
    }

    private void addHistory(Task task, TaskAction action, String note, Long doneBy) {
        TaskHistory history = new TaskHistory();
        history.setTaskId(task.getTaskId());
        history.setAction(action);
        history.setNote(note);
        history.setDoneBy(doneBy);
        taskHistoryDao.insert(history);
    }
}
