package com.optiserve.engine.bo.impl;

import com.optiserve.common.enums.Priority;
import com.optiserve.engine.bo.AssignmentBO;
import com.optiserve.engine.bo.EngineResult;
import com.optiserve.engine.bo.EngineResult.Candidate;
import com.optiserve.engine.bo.EngineResult.Excluded;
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

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The OptiServe auto-assignment engine.
 *
 * 1. Checks (an employee who fails one cannot get the task):
 *    active, marked PRESENT today, shift running now, fewer than MAX_OPEN_TASKS open tasks,
 *    has a skill the task needs, not taken off this task by an escalation,
 *    enough time left in the shift for the open work plus this task.
 * 2. Five scores from 0 to 100:
 *    skill (primary 100, secondary 60), floor proximity, pending workload,
 *    remaining shift buffer, room priority (task priority + room type).
 * 3. Total = sum(score x weight of the active mode) / 100.
 *    The weights come from the mode_weights table, so switching the mode
 *    (SKILL_PRIORITY or TURNAROUND_PRIORITY) changes who wins.
 * 4. The best total gets the task. The assignment and its five scores are saved.
 */
public class AssignmentBOImpl implements AssignmentBO {

    /** An employee with this many open tasks gets no more. */
    static final int MAX_OPEN_TASKS = 4;
    /** Minutes that must still be left in the shift after the open work and this task. */
    static final int MIN_BUFFER_MINUTES = 10;

    private static final int PRIMARY_SKILL_SCORE = 100;
    private static final int SECONDARY_SKILL_SCORE = 60;
    private static final int[] PROXIMITY_BY_FLOOR_DISTANCE = {100, 75, 50, 25, 25};

    private final TemplateSkillDao templateSkillDao;
    private final TaskTemplateDao taskTemplateDao;
    private final TaskDao taskDao;
    private final EscalationDao escalationDao;
    private final RoomDao roomDao;
    private final EmployeeDao employeeDao;
    private final EmployeeSkillDao employeeSkillDao;
    private final AttendanceDao attendanceDao;
    private final ShiftDao shiftDao;
    private final AssignmentDao assignmentDao;
    private final AssignmentScoreDao assignmentScoreDao;
    private final EngineSettingDao engineSettingDao;
    private final ModeWeightDao modeWeightDao;
    private final Clock clock;

    public AssignmentBOImpl(TemplateSkillDao templateSkillDao, TaskTemplateDao taskTemplateDao, TaskDao taskDao,
                            EscalationDao escalationDao, RoomDao roomDao, EmployeeDao employeeDao,
                            EmployeeSkillDao employeeSkillDao, AttendanceDao attendanceDao, ShiftDao shiftDao,
                            AssignmentDao assignmentDao, AssignmentScoreDao assignmentScoreDao,
                            EngineSettingDao engineSettingDao, ModeWeightDao modeWeightDao) {
        this(templateSkillDao, taskTemplateDao, taskDao, escalationDao, roomDao, employeeDao, employeeSkillDao,
                attendanceDao, shiftDao, assignmentDao, assignmentScoreDao, engineSettingDao, modeWeightDao,
                Clock.systemDefaultZone());
    }

    /** Same as above, with a fixed clock for the tests. */
    public AssignmentBOImpl(TemplateSkillDao templateSkillDao, TaskTemplateDao taskTemplateDao, TaskDao taskDao,
                            EscalationDao escalationDao, RoomDao roomDao, EmployeeDao employeeDao,
                            EmployeeSkillDao employeeSkillDao, AttendanceDao attendanceDao, ShiftDao shiftDao,
                            AssignmentDao assignmentDao, AssignmentScoreDao assignmentScoreDao,
                            EngineSettingDao engineSettingDao, ModeWeightDao modeWeightDao, Clock clock) {
        this.templateSkillDao = templateSkillDao;
        this.taskTemplateDao = taskTemplateDao;
        this.taskDao = taskDao;
        this.escalationDao = escalationDao;
        this.roomDao = roomDao;
        this.employeeDao = employeeDao;
        this.employeeSkillDao = employeeSkillDao;
        this.attendanceDao = attendanceDao;
        this.shiftDao = shiftDao;
        this.assignmentDao = assignmentDao;
        this.assignmentScoreDao = assignmentScoreDao;
        this.engineSettingDao = engineSettingDao;
        this.modeWeightDao = modeWeightDao;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ evaluate

    @Override
    public EngineResult evaluate(Task task) {
        EngineMode mode = activeMode();
        ModeWeight weights = modeWeightDao.findById(mode)
                .orElseThrow(() -> new IllegalStateException("No weights saved for mode " + mode));

        LocalDateTime now = LocalDateTime.now(clock);
        Map<Long, TaskTemplate> templates = templatesById();
        Set<Long> neededSkills = skillsNeededBy(task);
        int taskMinutes = minutesOf(task, templates);
        Short taskFloor = floorOf(task);
        int roomPriority = roomPriority(task);
        Map<Long, AttendanceStatus> attendance = attendanceOn(now.toLocalDate());
        Map<Long, Shift> shifts = shiftsById();
        Set<Long> takenOff = employeesTakenOffBy(task);

        List<Candidate> ranked = new ArrayList<>();
        List<Excluded> excluded = new ArrayList<>();

        for (Employee employee : employeeDao.findAll()) {
            SkillLevel level = bestSkillLevel(employee, neededSkills);
            boolean skillMatch = level != null;
            if (!skillMatch) {
                excluded.add(new Excluded(employee, "No matching skill", false));
                continue;
            }
            if (!Boolean.TRUE.equals(employee.getIsActive())) {
                excluded.add(new Excluded(employee, "Not active", true));
                continue;
            }
            AttendanceStatus status = attendance.get(employee.getEmployeeId());
            if (status != AttendanceStatus.PRESENT) {
                String reason = status == null ? "Not marked present today" : "Marked " + status.name() + " today";
                excluded.add(new Excluded(employee, reason, true));
                continue;
            }
            Shift shift = shifts.get(employee.getShiftId());
            int minutesLeftInShift = minutesLeftInShift(shift, now);
            if (minutesLeftInShift <= 0) {
                excluded.add(new Excluded(employee, "Off shift (" + shiftText(shift) + ")", true));
                continue;
            }
            List<Task> open = openTasksOf(employee, task);
            if (open.size() >= MAX_OPEN_TASKS) {
                excluded.add(new Excluded(employee, "Workload limit (" + MAX_OPEN_TASKS + " open tasks)", true));
                continue;
            }
            if (takenOff.contains(employee.getEmployeeId())) {
                excluded.add(new Excluded(employee, "Taken off this task by an escalation", true));
                continue;
            }
            int openMinutes = 0;
            for (Task t : open) {
                openMinutes += minutesOf(t, templates);
            }
            int buffer = minutesLeftInShift - openMinutes - taskMinutes;
            if (buffer < MIN_BUFFER_MINUTES) {
                excluded.add(new Excluded(employee, "Shift ending (buffer " + Math.max(0, buffer) + " min)", true));
                continue;
            }

            int skillScore = level == SkillLevel.PRIMARY ? PRIMARY_SKILL_SCORE : SECONDARY_SKILL_SCORE;
            int proximityScore = proximity(currentFloorOf(employee, open), taskFloor);
            int workloadScore = Math.max(0, 100 - 25 * open.size());
            int bufferScore = clamp((int) Math.round((buffer - 15) / 105.0 * 100));
            // Urgent work in better rooms favours the employee who can finish soonest.
            int priorityScore = (int) Math.round(roomPriority * ((proximityScore + workloadScore) / 2.0) / 100.0);

            int total = (int) Math.round((skillScore * weights.getSkillPct()
                    + proximityScore * weights.getFloorProximityPct()
                    + workloadScore * weights.getPendingWorkloadPct()
                    + bufferScore * weights.getShiftBufferPct()
                    + priorityScore * weights.getRoomPriorityPct()) / 100.0);

            ranked.add(new Candidate(employee, level == SkillLevel.PRIMARY ? "Primary" : "Secondary",
                    skillScore, proximityScore, workloadScore, bufferScore, priorityScore,
                    total, open.size(), buffer));
        }

        ranked.sort(Comparator.comparingInt(Candidate::total).reversed()
                .thenComparingInt(Candidate::openTasks)
                .thenComparing(Comparator.comparingInt(Candidate::floorProximityScore).reversed())
                .thenComparing(c -> c.employee().getFullName()));
        return new EngineResult(mode, weights, ranked, excluded);
    }

    // ------------------------------------------------------------------ assign

    @Override
    public Optional<Candidate> autoAssign(Task task) {
        EngineResult result = evaluate(task);
        Candidate best = result.best();
        if (best == null) {
            return Optional.empty();
        }
        Assignment saved = save(task, best.employee(), result.mode(), AssignmentType.AUTO, null, null);

        AssignmentScore score = new AssignmentScore();
        score.setAssignmentId(saved.getAssignmentId());
        score.setSkillScore((short) best.skillScore());
        score.setFloorProximityScore((short) best.floorProximityScore());
        score.setPendingWorkloadScore((short) best.pendingWorkloadScore());
        score.setShiftBufferScore((short) best.shiftBufferScore());
        score.setRoomPriorityScore((short) best.roomPriorityScore());
        assignmentScoreDao.insert(score);
        return Optional.of(best);
    }

    @Override
    public void assignManually(Task task, Employee employee, String reason, Long assignedBy) {
        save(task, employee, activeMode(), AssignmentType.OVERRIDE, reason, assignedBy);
    }

    /** Puts the employee on the task and keeps a row in the assignments table. */
    private Assignment save(Task task, Employee employee, EngineMode mode, AssignmentType type,
                            String reason, Long assignedBy) {
        taskDao.assignEmployee(task.getTaskId(), employee.getEmployeeId());

        Assignment assignment = new Assignment();
        assignment.setTaskId(task.getTaskId());
        assignment.setEmployeeId(employee.getEmployeeId());
        assignment.setMode(mode);
        assignment.setType(type);
        assignment.setOverrideReason(reason);
        assignment.setAssignedBy(assignedBy);
        return assignmentDao.insert(assignment);
    }

    // ------------------------------------------------------------------ helpers

    private EngineMode activeMode() {
        return engineSettingDao.getSettings()
                .map(EngineSetting::getActiveMode)
                .orElse(EngineMode.SKILL_PRIORITY);
    }

    private Map<Long, TaskTemplate> templatesById() {
        Map<Long, TaskTemplate> map = new HashMap<>();
        for (TaskTemplate template : taskTemplateDao.findAll()) {
            map.put(template.getTemplateId(), template);
        }
        return map;
    }

    private int minutesOf(Task task, Map<Long, TaskTemplate> templates) {
        TaskTemplate template = templates.get(task.getTemplateId());
        return template == null || template.getDurationMin() == null ? 30 : template.getDurationMin();
    }

    private Set<Long> skillsNeededBy(Task task) {
        Set<Long> skillIds = new HashSet<>();
        for (TemplateSkill templateSkill : templateSkillDao.findByTemplate(task.getTemplateId())) {
            skillIds.add(templateSkill.getSkillId());
        }
        return skillIds;
    }

    /** PRIMARY if a needed skill is a primary skill, SECONDARY if only secondary, null if none. */
    private SkillLevel bestSkillLevel(Employee employee, Set<Long> neededSkills) {
        if (neededSkills.isEmpty()) {
            return SkillLevel.PRIMARY;
        }
        SkillLevel best = null;
        for (EmployeeSkill skill : employeeSkillDao.findByEmployee(employee.getEmployeeId())) {
            if (neededSkills.contains(skill.getSkillId())) {
                if (skill.getSkillLevel() == SkillLevel.PRIMARY) {
                    return SkillLevel.PRIMARY;
                }
                best = SkillLevel.SECONDARY;
            }
        }
        return best;
    }

    private Map<Long, AttendanceStatus> attendanceOn(LocalDate day) {
        Map<Long, AttendanceStatus> map = new HashMap<>();
        for (Attendance row : attendanceDao.findByDate(day)) {
            map.put(row.getEmployeeId(), row.getStatus());
        }
        return map;
    }

    private Map<Long, Shift> shiftsById() {
        Map<Long, Shift> map = new HashMap<>();
        for (Shift shift : shiftDao.findAll()) {
            map.put(shift.getShiftId(), shift);
        }
        return map;
    }

    /** Minutes until the shift ends, or 0 when the shift is not running now. Handles the night shift. */
    static int minutesLeftInShift(Shift shift, LocalDateTime now) {
        if (shift == null) {
            return 0;
        }
        LocalDateTime start = now.toLocalDate().atTime(shift.getStartTime());
        LocalDateTime end = now.toLocalDate().atTime(shift.getEndTime());
        if (!end.isAfter(start)) {              // overnight, e.g. 22:00 - 06:00
            if (!now.isBefore(start)) {
                end = end.plusDays(1);
            } else {
                start = start.minusDays(1);
            }
        }
        if (now.isBefore(start) || !now.isBefore(end)) {
            return 0;
        }
        return (int) Duration.between(now, end).toMinutes();
    }

    private static String shiftText(Shift shift) {
        return shift == null ? "no shift" : shift.getStartTime() + "-" + shift.getEndTime();
    }

    /** Employees who were on this task before an escalation took it away from them. */
    private Set<Long> employeesTakenOffBy(Task task) {
        Set<Long> ids = new HashSet<>();
        if (task.getTaskId() == null) {
            return ids;
        }
        for (Escalation escalation : escalationDao.findByTask(task.getTaskId())) {
            if (escalation.getFromEmployeeId() != null) {
                ids.add(escalation.getFromEmployeeId());
            }
        }
        return ids;
    }

    /** Open tasks of the employee, oldest first, without the task being assigned now. */
    private List<Task> openTasksOf(Employee employee, Task current) {
        List<Task> open = new ArrayList<>();
        for (Task t : taskDao.findByEmployee(employee.getEmployeeId())) {
            if (t.getCompletedAt() == null && !t.getTaskId().equals(current.getTaskId())) {
                open.add(t);
            }
        }
        open.sort(Comparator.comparing(Task::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())));
        return open;
    }

    /** Where the employee will be: the floor of the last open task, else the current floor, else the home floor. */
    private Short currentFloorOf(Employee employee, List<Task> open) {
        if (!open.isEmpty()) {
            Short floor = floorOf(open.get(open.size() - 1));
            if (floor != null) {
                return floor;
            }
        }
        return employee.getCurrentFloor() != null ? employee.getCurrentFloor() : employee.getHomeFloor();
    }

    private Short floorOf(Task task) {
        if (task.getFloorNo() != null) {
            return task.getFloorNo();
        }
        if (task.getRoomNo() == null) {
            return null;
        }
        return roomDao.findById(task.getRoomNo()).map(Room::getFloorNo).orElse(null);
    }

    private static int proximity(Short employeeFloor, Short taskFloor) {
        if (employeeFloor == null || taskFloor == null) {
            return PROXIMITY_BY_FLOOR_DISTANCE[2];
        }
        int distance = Math.min(4, Math.abs(employeeFloor - taskFloor));
        return PROXIMITY_BY_FLOOR_DISTANCE[distance];
    }

    /** LOW 25, MEDIUM 50, HIGH 75, CRITICAL 100, plus 10 for a deluxe room and 20 for a suite. */
    private int roomPriority(Task task) {
        int value = switch (task.getPriority() == null ? Priority.MEDIUM : task.getPriority()) {
            case LOW -> 25;
            case MEDIUM -> 50;
            case HIGH -> 75;
            case CRITICAL -> 100;
        };
        if (task.getRoomNo() != null) {
            RoomType type = roomDao.findById(task.getRoomNo()).map(Room::getRoomType).orElse(null);
            if (type == RoomType.DELUXE) {
                value += 10;
            } else if (type == RoomType.SUITE) {
                value += 20;
            }
        }
        return Math.min(100, value);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
