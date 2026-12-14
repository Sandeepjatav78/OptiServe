package com.optiserve.staff.entity;

/** One row of the employee_skills table. */
public class EmployeeSkill {

    private Long employeeId;
    private Long skillId;
    private SkillLevel skillLevel;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public SkillLevel getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(SkillLevel skillLevel) {
        this.skillLevel = skillLevel;
    }

    public String toString() {
        return "EmployeeSkill{"
                + "employeeId=" + employeeId
                + ", skillId=" + skillId
                + ", skillLevel=" + skillLevel
                + "}";
    }
}
