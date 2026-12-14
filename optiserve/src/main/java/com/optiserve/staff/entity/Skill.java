package com.optiserve.staff.entity;

/** One row of the skills table. */
public class Skill {

    private Long skillId;
    private String name;

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String toString() {
        return "Skill{"
                + "skillId=" + skillId
                + ", name=" + name
                + "}";
    }
}
