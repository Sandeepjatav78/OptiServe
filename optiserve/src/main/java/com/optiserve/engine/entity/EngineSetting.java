package com.optiserve.engine.entity;

import java.time.OffsetDateTime;

/** One row of the engine_settings table. */
public class EngineSetting {

    private Short settingsId;
    private EngineMode activeMode;
    private Long updatedBy;
    private OffsetDateTime updatedAt;

    public Short getSettingsId() {
        return settingsId;
    }

    public void setSettingsId(Short settingsId) {
        this.settingsId = settingsId;
    }

    public EngineMode getActiveMode() {
        return activeMode;
    }

    public void setActiveMode(EngineMode activeMode) {
        this.activeMode = activeMode;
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
        return "EngineSetting{"
                + "settingsId=" + settingsId
                + ", activeMode=" + activeMode
                + ", updatedBy=" + updatedBy
                + ", updatedAt=" + updatedAt
                + "}";
    }
}
