package com.optiserve.task.bo.impl;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.engine.bo.AssignmentBO;
import com.optiserve.engine.bo.EngineResult;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.entity.Employee;
import com.optiserve.support.NoTransaction;
import com.optiserve.task.dao.EscalationDao;
import com.optiserve.task.dao.TaskDao;
import com.optiserve.task.dao.TaskHistoryDao;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Escalation;
import com.optiserve.task.entity.EscalationIssue;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskAction;
import com.optiserve.task.entity.TaskHistory;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskBOImplTest {

    private final TaskDao taskDao = mock(TaskDao.class);
    private final TaskTemplateDao taskTemplateDao = mock(TaskTemplateDao.class);
    private final TaskHistoryDao taskHistoryDao = mock(TaskHistoryDao.class);
    private final RoomDao roomDao = mock(RoomDao.class);
    private final EmployeeDao employeeDao = mock(EmployeeDao.class);
    private final EscalationDao escalationDao = mock(EscalationDao.class);
    private final AssignmentBO assignmentBO = mock(AssignmentBO.class);
    private final TaskBOImpl taskBO = new TaskBOImpl(new NoTransaction(), taskDao, taskTemplateDao, taskHistoryDao,
            roomDao, employeeDao, escalationDao, assignmentBO);

    private static EngineResult.Candidate candidate(Long employeeId, String name) {
        Employee employee = new Employee();
        employee.setEmployeeId(employeeId);
        employee.setFullName(name);
        return new EngineResult.Candidate(employee, "Primary", 100, 100, 100, 80, 50, 92, 0, 120);
    }

    private Task task(Long employeeId, boolean started, TaskSource source) {
        Task task = new Task();
        task.setTaskId(50L);
        task.setTaskCode("TSK050");
        task.setSource(source);
        task.setRoomNo(101);
        task.setPriority(Priority.MEDIUM);
        task.setAssignedEmployeeId(employeeId);
        if (started) {
            task.setStartedAt(OffsetDateTime.now());
        }
        when(taskDao.findById(50L)).thenReturn(Optional.of(task));
        return task;
    }

    private void roomIs(RoomStatus status) {
        Room room = new Room();
        room.setRoomNo(101);
        room.setStatus(status);
        when(roomDao.findById(101)).thenReturn(Optional.of(room));
    }

    private TaskAction lastHistoryAction() {
        ArgumentCaptor<TaskHistory> captor = ArgumentCaptor.forClass(TaskHistory.class);
        verify(taskHistoryDao).insert(captor.capture());
        return captor.getValue().getAction();
    }

    @Test
    void createTaskUsesTheTemplateDefaultsAndWritesHistory() {
        TaskTemplate template = new TaskTemplate();
        template.setDefaultPriority(Priority.HIGH);
        template.setDurationMin(30);
        when(taskTemplateDao.findById(1L)).thenReturn(Optional.of(template));
        roomIs(RoomStatus.CLEANING);
        Task saved = new Task();
        saved.setTaskId(50L);
        when(taskDao.insert(any())).thenReturn(saved);
        when(taskDao.findById(50L)).thenReturn(Optional.of(saved));
        when(assignmentBO.autoAssign(saved)).thenReturn(Optional.empty());

        taskBO.createTask(1L, TaskSource.MANUAL, null, 101, "Clean it", null, 9L);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskDao).insert(captor.capture());
        assertEquals(Priority.HIGH, captor.getValue().getPriority());
        assertTrue(captor.getValue().getDueAt().isAfter(OffsetDateTime.now().plusMinutes(29)));
        assertEquals(TaskAction.CREATED, lastHistoryAction());
    }

    @Test
    void createTaskWritesAnAssignedHistoryWhenAnEmployeeIsFound() {
        TaskTemplate template = new TaskTemplate();
        template.setDefaultPriority(Priority.LOW);
        template.setDurationMin(15);
        when(taskTemplateDao.findById(1L)).thenReturn(Optional.of(template));
        roomIs(RoomStatus.OCCUPIED);
        Task saved = new Task();
        saved.setTaskId(50L);
        when(taskDao.insert(any())).thenReturn(saved);
        when(taskDao.findById(50L)).thenReturn(Optional.of(saved));
        when(assignmentBO.autoAssign(saved)).thenReturn(Optional.of(candidate(4L, "Asha Rao")));

        taskBO.createTask(1L, TaskSource.MANUAL, null, 101, "Clean it", Priority.LOW, 9L);

        ArgumentCaptor<TaskHistory> captor = ArgumentCaptor.forClass(TaskHistory.class);
        verify(taskHistoryDao, org.mockito.Mockito.times(2)).insert(captor.capture());
        assertEquals(TaskAction.ASSIGNED, captor.getAllValues().get(1).getAction());
    }

    @Test
    void createTaskRefusesAnUnknownRoom() {
        TaskTemplate template = new TaskTemplate();
        when(taskTemplateDao.findById(1L)).thenReturn(Optional.of(template));
        when(roomDao.findById(999)).thenReturn(Optional.empty());

        assertThrows(BusinessRuleException.class, () -> taskBO.createTask(1L, TaskSource.MANUAL, null, 999, "x", null, 9L));
        verify(taskDao, never()).insert(any());
    }

    @Test
    void startNeedsAnEmployee() {
        task(null, false, TaskSource.MANUAL);

        assertThrows(BusinessRuleException.class, () -> taskBO.start(50L, 9L));
        verify(taskDao, never()).markStarted(any());
    }

    @Test
    void startMarksTheTaskAndWritesHistory() {
        task(4L, false, TaskSource.MANUAL);

        taskBO.start(50L, 9L);

        verify(taskDao).markStarted(50L);
        assertEquals(TaskAction.STARTED, lastHistoryAction());
    }

    @Test
    void completeNeedsAStartedTask() {
        task(4L, false, TaskSource.MANUAL);

        assertThrows(BusinessRuleException.class, () -> taskBO.complete(50L, "done", 9L));
        verify(taskDao, never()).markCompleted(any(), any());
    }

    @Test
    void completingTheCheckOutCleaningSendsTheRoomToInspection() {
        task(4L, true, TaskSource.CHECK_OUT);
        roomIs(RoomStatus.CLEANING);

        taskBO.complete(50L, "done", 9L);

        verify(taskDao).markCompleted(50L, "done");
        verify(roomDao).updateStatus(101, RoomStatus.INSPECTION_PENDING);
    }

    @Test
    void completingAnotherKindOfTaskLeavesTheRoomAlone() {
        task(4L, true, TaskSource.SERVICE_REQUEST);

        taskBO.complete(50L, "done", 9L);

        verify(roomDao, never()).updateStatus(any(), any());
    }

    @Test
    void completingARepairSendsTheRoomToInspection() {
        task(4L, true, TaskSource.MAINTENANCE);
        roomIs(RoomStatus.MAINTENANCE);

        taskBO.complete(50L, "fixed", 9L);

        verify(roomDao).updateStatus(101, RoomStatus.INSPECTION_PENDING);
    }

    @Test
    void floorTaskNeedsAFloorFromOneToFive() {
        assertThrows(BusinessRuleException.class, () -> taskBO.createFloorTask(1L, TaskSource.INTERNAL_REQUEST, "IR-1", (short) 6, "x", null, 9L));
        assertThrows(BusinessRuleException.class, () -> taskBO.createFloorTask(1L, TaskSource.INTERNAL_REQUEST, "IR-1", null, "x", null, 9L));
        verify(taskDao, never()).insert(any());
    }

    @Test
    void floorTaskHasAFloorAndNoRoom() {
        TaskTemplate template = new TaskTemplate();
        template.setDefaultPriority(Priority.LOW);
        template.setDurationMin(20);
        when(taskTemplateDao.findById(12L)).thenReturn(Optional.of(template));
        Task saved = new Task();
        saved.setTaskId(50L);
        when(taskDao.insert(any())).thenReturn(saved);
        when(taskDao.findById(50L)).thenReturn(Optional.of(saved));
        when(assignmentBO.autoAssign(saved)).thenReturn(Optional.empty());

        taskBO.createFloorTask(12L, TaskSource.INTERNAL_REQUEST, "IR-1", (short) 3, "Deliver towels", null, 9L);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskDao).insert(captor.capture());
        assertEquals((short) 3, captor.getValue().getFloorNo());
        assertEquals(null, captor.getValue().getRoomNo());
    }

    private Employee employee(boolean active) {
        Employee employee = new Employee();
        employee.setEmployeeId(4L);
        employee.setFullName("Asha Rao");
        employee.setIsActive(active);
        when(employeeDao.findById(4L)).thenReturn(Optional.of(employee));
        return employee;
    }

    @Test
    void assignPutsTheChosenEmployeeOnAPendingTaskAndWritesHistory() {
        Task task = task(null, false, TaskSource.MANUAL);
        Employee employee = employee(true);

        taskBO.assign(50L, 4L, "Only one with a master key", 9L);

        verify(assignmentBO).assignManually(task, employee, "Only one with a master key", 9L);
        assertEquals(TaskAction.ASSIGNED, lastHistoryAction());
    }

    @Test
    void changingTheEmployeeIsWrittenAsReassigned() {
        task(3L, false, TaskSource.MANUAL);
        employee(true);

        taskBO.assign(50L, 4L, "Shift change", 9L);

        assertEquals(TaskAction.REASSIGNED, lastHistoryAction());
    }

    @Test
    void assignNeedsAReasonAnActiveEmployeeAndATaskThatIsNotStarted() {
        task(null, false, TaskSource.MANUAL);
        employee(true);
        assertThrows(BusinessRuleException.class, () -> taskBO.assign(50L, 4L, " ", 9L));

        employee(false);
        assertThrows(BusinessRuleException.class, () -> taskBO.assign(50L, 4L, "reason", 9L));

        task(3L, true, TaskSource.MANUAL);
        employee(true);
        assertThrows(BusinessRuleException.class, () -> taskBO.assign(50L, 4L, "reason", 9L));

        verify(assignmentBO, never()).assignManually(any(), any(), any(), any());
    }

    @Test
    void completeRunsTheWaitingQueue() {
        task(4L, true, TaskSource.MANUAL);
        Task waiting = new Task();
        waiting.setTaskId(60L);
        waiting.setPriority(Priority.HIGH);
        when(taskDao.findOpen()).thenReturn(List.of(waiting));
        when(assignmentBO.autoAssign(waiting)).thenReturn(Optional.of(candidate(4L, "Asha Rao")));

        taskBO.complete(50L, "done", 9L);

        verify(assignmentBO).autoAssign(waiting);
    }

    @Test
    void escalationTakesOldPriorityAndEmployeeFromTheTaskAndRunsTheEngineAgain() {
        task(3L, true, TaskSource.MANUAL);
        when(escalationDao.insert(any())).thenAnswer(i -> i.getArgument(0));
        when(assignmentBO.autoAssign(any())).thenReturn(Optional.of(candidate(7L, "Ravi Kumar")));

        Escalation saved = taskBO.escalate(50L, EscalationIssue.DELAY, "Too slow", Priority.HIGH, 9L);

        assertEquals(Priority.MEDIUM, saved.getOldPriority());
        assertEquals(Priority.HIGH, saved.getNewPriority());
        assertEquals(3L, saved.getFromEmployeeId());
        assertEquals(9L, saved.getEscalatedBy());
        assertEquals(7L, saved.getToEmployeeId());
        verify(taskDao).updatePriority(50L, Priority.HIGH);
        verify(taskDao).unassign(50L);
        verify(escalationDao).update(saved);
    }

    @Test
    void escalationKeepsThePriorityWhenNoneIsGivenAndWaitsWhenNobodyIsFree() {
        task(3L, false, TaskSource.MANUAL);
        when(escalationDao.insert(any())).thenAnswer(i -> i.getArgument(0));
        when(assignmentBO.autoAssign(any())).thenReturn(Optional.empty());

        Escalation saved = taskBO.escalate(50L, EscalationIssue.STAFF_UNAVAILABLE, "Went home", null, 9L);

        assertEquals(Priority.MEDIUM, saved.getNewPriority());
        assertEquals(null, saved.getToEmployeeId());
        verify(taskDao, never()).updatePriority(any(), any());
        verify(escalationDao, never()).update(any());
    }

    @Test
    void escalationRefusesALowerPriorityOrAMissingReason() {
        task(3L, false, TaskSource.MANUAL);

        assertThrows(BusinessRuleException.class, () -> taskBO.escalate(50L, EscalationIssue.DELAY, "x", Priority.LOW, 9L));
        assertThrows(BusinessRuleException.class, () -> taskBO.escalate(50L, EscalationIssue.DELAY, " ", null, 9L));
        verify(escalationDao, never()).insert(any());
    }
}
