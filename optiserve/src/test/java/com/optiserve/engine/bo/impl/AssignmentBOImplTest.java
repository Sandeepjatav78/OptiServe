package com.optiserve.engine.bo.impl;

import com.optiserve.engine.dao.AssignmentDao;
import com.optiserve.engine.dao.EngineSettingDao;
import com.optiserve.engine.entity.Assignment;
import com.optiserve.engine.entity.AssignmentType;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.EngineSetting;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.dao.EmployeeSkillDao;
import com.optiserve.staff.entity.Employee;
import com.optiserve.staff.entity.EmployeeSkill;
import com.optiserve.task.dao.TaskDao;
import com.optiserve.task.dao.TemplateSkillDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TemplateSkill;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssignmentBOImplTest {

    private final TemplateSkillDao templateSkillDao = mock(TemplateSkillDao.class);
    private final EmployeeDao employeeDao = mock(EmployeeDao.class);
    private final EmployeeSkillDao employeeSkillDao = mock(EmployeeSkillDao.class);
    private final TaskDao taskDao = mock(TaskDao.class);
    private final AssignmentDao assignmentDao = mock(AssignmentDao.class);
    private final EngineSettingDao engineSettingDao = mock(EngineSettingDao.class);
    private final AssignmentBOImpl assignmentBO = new AssignmentBOImpl(
            templateSkillDao, employeeDao, employeeSkillDao, taskDao, assignmentDao, engineSettingDao);

    private final Task task = newTask();

    private Task newTask() {
        Task task = new Task();
        task.setTaskId(50L);
        task.setTemplateId(1L);
        return task;
    }

    private Employee employee(long id, boolean active, long... skillIds) {
        Employee employee = new Employee();
        employee.setEmployeeId(id);
        employee.setFullName("Employee " + id);
        employee.setIsActive(active);
        EmployeeSkill[] skills = new EmployeeSkill[skillIds.length];
        for (int i = 0; i < skillIds.length; i++) {
            skills[i] = new EmployeeSkill();
            skills[i].setSkillId(skillIds[i]);
        }
        when(employeeSkillDao.findByEmployee(id)).thenReturn(List.of(skills));
        return employee;
    }

    private void taskNeedsSkill(long skillId) {
        TemplateSkill templateSkill = new TemplateSkill();
        templateSkill.setSkillId(skillId);
        when(templateSkillDao.findByTemplate(1L)).thenReturn(List.of(templateSkill));
    }

    private void openTasksOf(long employeeId, int open) {
        Task[] tasks = new Task[open];
        for (int i = 0; i < open; i++) {
            tasks[i] = new Task();
        }
        when(taskDao.findByEmployee(employeeId)).thenReturn(List.of(tasks));
    }

    @Test
    void choosesTheSkilledEmployeeWithTheFewestOpenTasks() {
        taskNeedsSkill(7);
        Employee busy = employee(1, true, 7);
        Employee lessBusy = employee(2, true, 7);
        Employee wrongSkill = employee(3, true, 8);
        when(employeeDao.findAll()).thenReturn(List.of(busy, lessBusy, wrongSkill));
        openTasksOf(1, 3);
        openTasksOf(2, 1);
        openTasksOf(3, 0);                          // free, but has the wrong skill
        EngineSetting setting = new EngineSetting();
        setting.setActiveMode(EngineMode.TURNAROUND_PRIORITY);
        when(engineSettingDao.getSettings()).thenReturn(Optional.of(setting));

        Optional<Employee> chosen = assignmentBO.autoAssign(task);

        assertEquals(2L, chosen.orElseThrow().getEmployeeId());
        verify(taskDao).assignEmployee(50L, 2L);
        ArgumentCaptor<Assignment> captor = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentDao).insert(captor.capture());
        assertEquals(AssignmentType.AUTO, captor.getValue().getType());
        assertEquals(EngineMode.TURNAROUND_PRIORITY, captor.getValue().getMode());
    }

    @Test
    void completedTasksDoNotCountAsBusy() {
        taskNeedsSkill(7);
        Employee first = employee(1, true, 7);
        Employee second = employee(2, true, 7);
        when(employeeDao.findAll()).thenReturn(List.of(first, second));
        Task done = new Task();
        done.setCompletedAt(OffsetDateTime.now());
        when(taskDao.findByEmployee(1L)).thenReturn(List.of(done, done));
        openTasksOf(2, 1);
        when(engineSettingDao.getSettings()).thenReturn(Optional.empty());

        assertEquals(1L, assignmentBO.autoAssign(task).orElseThrow().getEmployeeId());
    }

    @Test
    void inactiveEmployeesAreSkipped() {
        taskNeedsSkill(7);
        Employee inactive = employee(1, false, 7);
        when(employeeDao.findAll()).thenReturn(List.of(inactive));

        assertTrue(assignmentBO.autoAssign(task).isEmpty());
        verify(taskDao, never()).assignEmployee(any(), any());
        verify(assignmentDao, never()).insert(any());
    }

    @Test
    void aTaskWithoutSkillsCanGoToAnyActiveEmployee() {
        when(templateSkillDao.findByTemplate(1L)).thenReturn(List.of());
        Employee anyone = employee(1, true);
        when(employeeDao.findAll()).thenReturn(List.of(anyone));
        openTasksOf(1, 0);
        when(engineSettingDao.getSettings()).thenReturn(Optional.empty());

        assertEquals(1L, assignmentBO.autoAssign(task).orElseThrow().getEmployeeId());
    }

    @Test
    void aManualAssignmentIsSavedAsAnOverrideWithItsReason() {
        Employee employee = employee(2, true, 7);
        when(engineSettingDao.getSettings()).thenReturn(Optional.empty());

        assignmentBO.assignManually(task, employee, "Guest asked for her", 9L);

        verify(taskDao).assignEmployee(50L, 2L);
        ArgumentCaptor<Assignment> captor = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentDao).insert(captor.capture());
        assertEquals(AssignmentType.OVERRIDE, captor.getValue().getType());
        assertEquals("Guest asked for her", captor.getValue().getOverrideReason());
        assertEquals(9L, captor.getValue().getAssignedBy());
    }
}
