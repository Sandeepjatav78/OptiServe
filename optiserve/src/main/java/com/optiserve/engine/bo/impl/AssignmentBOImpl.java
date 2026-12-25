package com.optiserve.engine.bo.impl;

import com.optiserve.engine.bo.AssignmentBO;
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

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Simple assignment: skill match first, then the least busy employee.
 * The full engine (floor distance, shift buffer, mode weights) comes in a later sprint.
 */
public class AssignmentBOImpl implements AssignmentBO {

    private final TemplateSkillDao templateSkillDao;
    private final EmployeeDao employeeDao;
    private final EmployeeSkillDao employeeSkillDao;
    private final TaskDao taskDao;
    private final AssignmentDao assignmentDao;
    private final EngineSettingDao engineSettingDao;

    public AssignmentBOImpl(TemplateSkillDao templateSkillDao, EmployeeDao employeeDao, EmployeeSkillDao employeeSkillDao,
                            TaskDao taskDao, AssignmentDao assignmentDao, EngineSettingDao engineSettingDao) {
        this.templateSkillDao = templateSkillDao;
        this.employeeDao = employeeDao;
        this.employeeSkillDao = employeeSkillDao;
        this.taskDao = taskDao;
        this.assignmentDao = assignmentDao;
        this.engineSettingDao = engineSettingDao;
    }

    public Optional<Employee> autoAssign(Task task) {
        Set<Long> neededSkills = skillsNeededBy(task);

        Employee best = null;
        int bestOpenTasks = 0;
        for (Employee employee : employeeDao.findAll()) {
            if (!Boolean.TRUE.equals(employee.getIsActive())) {
                continue;
            }
            if (!hasAllSkills(employee, neededSkills)) {
                continue;
            }
            int openTasks = countOpenTasks(employee);
            if (best == null || openTasks < bestOpenTasks) {
                best = employee;
                bestOpenTasks = openTasks;
            }
        }

        if (best == null) {
            return Optional.empty();
        }
        save(task, best, AssignmentType.AUTO, null, null);
        return Optional.of(best);
    }

    public void assignManually(Task task, Employee employee, String reason, Long assignedBy) {
        save(task, employee, AssignmentType.OVERRIDE, reason, assignedBy);
    }

    private Set<Long> skillsNeededBy(Task task) {
        Set<Long> skillIds = new HashSet<>();
        for (TemplateSkill templateSkill : templateSkillDao.findByTemplate(task.getTemplateId())) {
            skillIds.add(templateSkill.getSkillId());
        }
        return skillIds;
    }

    private boolean hasAllSkills(Employee employee, Set<Long> neededSkills) {
        Set<Long> ownSkills = new HashSet<>();
        for (EmployeeSkill employeeSkill : employeeSkillDao.findByEmployee(employee.getEmployeeId())) {
            ownSkills.add(employeeSkill.getSkillId());
        }
        return ownSkills.containsAll(neededSkills);
    }

    private int countOpenTasks(Employee employee) {
        int count = 0;
        for (Task task : taskDao.findByEmployee(employee.getEmployeeId())) {
            if (task.getCompletedAt() == null) {
                count++;
            }
        }
        return count;
    }

    /** Puts the employee on the task and keeps a row in the assignments table. */
    private void save(Task task, Employee employee, AssignmentType type, String reason, Long assignedBy) {
        taskDao.assignEmployee(task.getTaskId(), employee.getEmployeeId());

        Assignment assignment = new Assignment();
        assignment.setTaskId(task.getTaskId());
        assignment.setEmployeeId(employee.getEmployeeId());
        assignment.setMode(activeMode());
        assignment.setType(type);
        assignment.setOverrideReason(reason);
        assignment.setAssignedBy(assignedBy);
        assignmentDao.insert(assignment);
    }

    private EngineMode activeMode() {
        return engineSettingDao.getSettings()
                .map(EngineSetting::getActiveMode)
                .orElse(EngineMode.SKILL_PRIORITY);
    }
}
