package com.optiserve.task.entity;

/** One row of the template_skills table. */
public class TemplateSkill {

    private Long templateId;
    private Long skillId;

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String toString() {
        return "TemplateSkill{"
                + "templateId=" + templateId
                + ", skillId=" + skillId
                + "}";
    }
}
