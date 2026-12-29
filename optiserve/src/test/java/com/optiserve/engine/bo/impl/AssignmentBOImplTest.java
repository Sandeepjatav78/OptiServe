package com.optiserve.engine.bo.impl;

import com.optiserve.common.enums.Priority;
import com.optiserve.engine.bo.EngineResult;
import com.optiserve.engine.dao.AssignmentDao;
import com.optiserve.engine.dao.AssignmentScoreDao;
import com.optiserve.engine.dao.EngineSettingDao;
import com.optiserve.engine.dao.ModeWeightDao;
import com.optiserve.engine.entity.Assignment;
import com.optiserve.engine.entity.AssignmentScore;
import com.optiserve.engine.entity.AssignmentType;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.EngineSetting;
import com.optiserve.engine.entity.ModeWeight;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomType;
import com.optiserve.staff.dao.AttendanceDao;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.dao.EmployeeSkillDao;
import com.optiserve.staff.dao.ShiftDao;
import com.optiserve.staff.entity.Attendance;
import com.optiserve.staff.entity.AttendanceStatus;
import com.optiserve.staff.entity.Employee;
import com.optiserve.staff.entity.EmployeeSkill;
import com.optiserve.staff.entity.Shift;
import com.optiserve.staff.entity.SkillLevel;
import com.optiserve.task.dao.EscalationDao;
import com.optiserve.task.dao.TaskDao;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.dao.TemplateSkillDao;
import com.optiserve.task.entity.Escalation;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateSkill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssignmentBOImplTest {

    /** 10:00 on a fixed day, so the morning shift (06:00-14:00) is running with 240 minutes left. */
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 29);
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final Clock TEN_AM = Clock.fixed(TODAY.atTime(10, 0).atZone(ZONE).toInstant(), ZONE);

    private final TemplateSkillDao templateSkillDao = mock(TemplateSkillDao.class);
    private final TaskTemplateDao taskTemplateDao = mock(TaskTemplateDao.class);
    private final TaskDao taskDao = mock(TaskDao.class);
    private final EscalationDao escalationDao = mock(EscalationDao.class);
    private final RoomDao roomDao = mock(RoomDao.class);
    private final EmployeeDao employeeDao = mock(EmployeeDao.class);
    private final EmployeeSkillDao employeeSkillDao = mock(EmployeeSkillDao.class);
    private final AttendanceDao attendanceDao = mock(AttendanceDao.class);
    private final ShiftDao shiftDao = mock(ShiftDao.class);
    private final AssignmentDao assignmentDao = mock(AssignmentDao.class);
    private final AssignmentScoreDao assignmentScoreDao = mock(AssignmentScoreDao.class);
    private final EngineSettingDao engineSettingDao = mock(EngineSettingDao.class);
    private final ModeWeightDao modeWeightDao = mock(ModeWeightDao.class);
    private final AssignmentBOImpl engine = new AssignmentBOImpl(templateSkillDao, taskTemplateDao, taskDao,
            escalationDao, roomDao, employeeDao, employeeSkillDao, attendanceDao, shiftDao, assignmentDao,
            assignmentScoreDao, engineSettingDao, modeWeightDao, TEN_AM);

    private final List<Employee> employees = new ArrayList<>();
    private final List<Attendance> attendance = new ArrayList<>();
    private Task task;

    @BeforeEach
    void setUp() {
        Shift morning = shift(1L, "06:00", "14:00");
        Shift night = shift(3L, "22:00", "06:00");
        when(shiftDao.findAll()).thenReturn(List.of(morning, night));

        TaskTemplate cleaning = new TaskTemplate();
        cleaning.setTemplateId(1L);
        cleaning.setDurationMin(30);
        when(taskTemplateDao.findAll()).thenReturn(List.of(cleaning));
        TemplateSkill needsCleaning = new TemplateSkill();
        needsCleaning.setSkillId(1L);
        when(templateSkillDao.findByTemplate(1L)).thenReturn(List.of(needsCleaning));

        Room room = new Room();
        room.setRoomNo(301);
        room.setFloorNo((short) 3);
        room.setRoomType(RoomType.STANDARD);
        when(roomDao.findById(301)).thenReturn(Optional.of(room));

        weights(EngineMode.SKILL_PRIORITY, 40, 15, 15, 15, 15);
        weights(EngineMode.TURNAROUND_PRIORITY, 15, 25, 25, 20, 15);
        mode(EngineMode.SKILL_PRIORITY);

        when(employeeDao.findAll()).thenReturn(employees);
        when(attendanceDao.findByDate(TODAY)).thenReturn(attendance);
        when(escalationDao.findByTask(any())).thenReturn(List.of());
        when(assignmentDao.insert(any())).thenAnswer(i -> {
            Assignment a = i.getArgument(0);
            a.setAssignmentId(500L);
            return a;
        });

        task = new Task();
        task.setTaskId(50L);
        task.setTemplateId(1L);
        task.setRoomNo(301);
        task.setPriority(Priority.MEDIUM);
    }

    private static Shift shift(Long id, String start, String end) {
        Shift shift = new Shift();
        shift.setShiftId(id);
        shift.setStartTime(LocalTime.parse(start));
        shift.setEndTime(LocalTime.parse(end));
        return shift;
    }

    private void weights(EngineMode mode, int skill, int floor, int workload, int buffer, int priority) {
        ModeWeight w = new ModeWeight();
        w.setMode(mode);
        w.setSkillPct((short) skill);
        w.setFloorProximityPct((short) floor);
        w.setPendingWorkloadPct((short) workload);
        w.setShiftBufferPct((short) buffer);
        w.setRoomPriorityPct((short) priority);
        when(modeWeightDao.findById(mode)).thenReturn(Optional.of(w));
    }

    private void mode(EngineMode mode) {
        EngineSetting setting = new EngineSetting();
        setting.setActiveMode(mode);
        when(engineSettingDao.getSettings()).thenReturn(Optional.of(setting));
    }

    /** An active employee on the morning shift, present today, with the cleaning skill at the given level. */
    private Employee employee(long id, short floor, SkillLevel cleaning) {
        Employee e = new Employee();
        e.setEmployeeId(id);
        e.setFullName("Employee " + id);
        e.setIsActive(true);
        e.setShiftId(1L);
        e.setHomeFloor(floor);
        employees.add(e);
        List<EmployeeSkill> skills = new ArrayList<>();
        if (cleaning != null) {
            EmployeeSkill skill = new EmployeeSkill();
            skill.setEmployeeId(id);
            skill.setSkillId(1L);
            skill.setSkillLevel(cleaning);
            skills.add(skill);
        }
        when(employeeSkillDao.findByEmployee(id)).thenReturn(skills);
        when(taskDao.findByEmployee(id)).thenReturn(List.of());
        present(id, AttendanceStatus.PRESENT);
        return e;
    }

    private void present(long id, AttendanceStatus status) {
        attendance.removeIf(a -> a.getEmployeeId() == id);
        Attendance row = new Attendance();
        row.setEmployeeId(id);
        row.setStatus(status);
        attendance.add(row);
    }

    private void openTasks(long employeeId, int count, short floor) {
        List<Task> open = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Task t = new Task();
            t.setTaskId(100L + i);
            t.setTemplateId(1L);
            t.setFloorNo(floor);
            t.setCreatedAt(OffsetDateTime.now().minusMinutes(10 - i));
            open.add(t);
        }
        when(taskDao.findByEmployee(employeeId)).thenReturn(open);
    }

    private String reasonFor(EngineResult result, long employeeId) {
        return result.excluded().stream().filter(e -> e.employee().getEmployeeId() == employeeId)
                .findFirst().map(EngineResult.Excluded::reason).orElse("eligible");
    }

    @Test
    void scoresTheFiveParametersAndUsesTheWeightsOfTheActiveMode() {
        employee(1L, (short) 3, SkillLevel.PRIMARY);

        EngineResult.Candidate c = engine.evaluate(task).best();

        assertEquals(100, c.skillScore());
        assertEquals(100, c.floorProximityScore());       // same floor
        assertEquals(100, c.pendingWorkloadScore());      // no open tasks
        assertEquals(100, c.shiftBufferScore());          // 240 - 30 = 210 minutes left
        assertEquals(50, c.roomPriorityScore());          // MEDIUM, standard room
        assertEquals(93, c.total());                      // (100*40 + 100*15 + 100*15 + 100*15 + 50*15) / 100
    }

    @Test
    void switchingTheModeChangesWhoWins() {
        // Employee 1: primary skill, but one floor away and already has one open task.
        employee(1L, (short) 2, SkillLevel.PRIMARY);
        openTasks(1L, 1, (short) 2);
        // Employee 2: only a secondary skill, but free and on the same floor as the task.
        employee(2L, (short) 3, SkillLevel.SECONDARY);

        mode(EngineMode.SKILL_PRIORITY);
        assertEquals(1L, engine.evaluate(task).best().employee().getEmployeeId());

        mode(EngineMode.TURNAROUND_PRIORITY);
        assertEquals(2L, engine.evaluate(task).best().employee().getEmployeeId());
    }

    @Test
    void excludesEmployeesWhoFailAGateAndSaysWhy() {
        employee(1L, (short) 3, null);                                     // no skill
        employee(2L, (short) 3, SkillLevel.PRIMARY).setIsActive(false);    // not active
        employee(3L, (short) 3, SkillLevel.PRIMARY);
        present(3L, AttendanceStatus.LEAVE);                               // on leave
        employee(4L, (short) 3, SkillLevel.PRIMARY);
        attendance.removeIf(a -> a.getEmployeeId() == 4L);                 // not marked
        employee(5L, (short) 3, SkillLevel.PRIMARY).setShiftId(3L);        // night shift
        employee(6L, (short) 3, SkillLevel.PRIMARY);
        openTasks(6L, AssignmentBOImpl.MAX_OPEN_TASKS, (short) 3);         // too busy

        EngineResult result = engine.evaluate(task);

        assertFalse(result.hasCandidate());
        assertEquals("No matching skill", reasonFor(result, 1L));
        assertEquals("Not active", reasonFor(result, 2L));
        assertEquals("Marked LEAVE today", reasonFor(result, 3L));
        assertEquals("Not marked present today", reasonFor(result, 4L));
        assertTrue(reasonFor(result, 5L).startsWith("Off shift"));
        assertTrue(reasonFor(result, 6L).startsWith("Workload limit"));
        assertTrue(result.whyNone().startsWith("No eligible employee"));
    }

    @Test
    void anEmployeeTakenOffByAnEscalationIsNotChosenAgain() {
        employee(1L, (short) 3, SkillLevel.PRIMARY);
        employee(2L, (short) 1, SkillLevel.PRIMARY);
        Escalation escalation = new Escalation();
        escalation.setFromEmployeeId(1L);
        when(escalationDao.findByTask(50L)).thenReturn(List.of(escalation));

        EngineResult result = engine.evaluate(task);

        assertEquals(2L, result.best().employee().getEmployeeId());
        assertEquals("Taken off this task by an escalation", reasonFor(result, 1L));
    }

    @Test
    void autoAssignSavesTheAssignmentAndItsFiveScores() {
        employee(1L, (short) 3, SkillLevel.PRIMARY);

        Optional<EngineResult.Candidate> best = engine.autoAssign(task);

        assertTrue(best.isPresent());
        verify(taskDao).assignEmployee(50L, 1L);
        ArgumentCaptor<Assignment> assignment = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentDao).insert(assignment.capture());
        assertEquals(AssignmentType.AUTO, assignment.getValue().getType());
        assertEquals(EngineMode.SKILL_PRIORITY, assignment.getValue().getMode());
        ArgumentCaptor<AssignmentScore> score = ArgumentCaptor.forClass(AssignmentScore.class);
        verify(assignmentScoreDao).insert(score.capture());
        assertEquals(500L, score.getValue().getAssignmentId());
        assertEquals((short) 100, score.getValue().getSkillScore());
    }

    @Test
    void autoAssignSavesNothingWhenNobodyIsEligible() {
        employee(1L, (short) 3, null);

        assertTrue(engine.autoAssign(task).isEmpty());
        verify(taskDao, never()).assignEmployee(any(), any());
        verify(assignmentDao, never()).insert(any());
    }

    @Test
    void manualOverrideIsSavedWithItsReasonAndNoScores() {
        Employee e = employee(1L, (short) 3, SkillLevel.PRIMARY);

        engine.assignManually(task, e, "Guest asked for her", 9L);

        ArgumentCaptor<Assignment> assignment = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentDao).insert(assignment.capture());
        assertEquals(AssignmentType.OVERRIDE, assignment.getValue().getType());
        assertEquals("Guest asked for her", assignment.getValue().getOverrideReason());
        verify(assignmentScoreDao, never()).insert(any());
    }

    @Test
    void theNightShiftRunsOverMidnight() {
        Shift night = shift(3L, "22:00", "06:00");
        assertEquals(60, AssignmentBOImpl.minutesLeftInShift(night, LocalDateTime.of(TODAY, LocalTime.of(5, 0))));
        assertEquals(420, AssignmentBOImpl.minutesLeftInShift(night, LocalDateTime.of(TODAY, LocalTime.of(23, 0))));
        assertEquals(0, AssignmentBOImpl.minutesLeftInShift(night, LocalDateTime.of(TODAY, LocalTime.of(12, 0))));
    }
}
