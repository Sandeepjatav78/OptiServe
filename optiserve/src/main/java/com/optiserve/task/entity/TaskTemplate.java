package com.optiserve.task.entity;

import com.optiserve.common.enums.Priority;

import java.time.OffsetDateTime;

/** One row of the task_templates table. */
public class TaskTemplate {

    private Long templateId;
    private String name;
    private TemplateCategory category;
    private Integer durationMin;
    private Priority defaultPriority;
    private String description;
    private Boolean isSystem;
    private Long updatedBy;
    private OffsetDateTime updatedAt;

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TemplateCategory getCategory() {
        return category;
    }

    public void setCategory(TemplateCategory category) {
        this.category = category;
    }

    public Integer getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(Integer durationMin) {
        this.durationMin = durationMin;
    }

    public Priority getDefaultPriority() {
        return defaultPriority;
    }

    public void setDefaultPriority(Priority defaultPriority) {
        this.defaultPriority = defaultPriority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsSystem() {
        return isSystem;
    }

    public void setIsSystem(Boolean isSystem) {
        this.isSystem = isSystem;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String toString() {
        return "TaskTemplate{"
                + "templateId=" + templateId
                + ", name=" + name
                + ", category=" + category
                + ", durationMin=" + durationMin
                + ", defaultPriority=" + defaultPriority
                + ", description=" + description
                + ", isSystem=" + isSystem
                + ", updatedBy=" + updatedBy
                + ", updatedAt=" + updatedAt
                + "}";
    }
}
