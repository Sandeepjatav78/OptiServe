package com.optiserve.frontdesk.entity;

import java.time.OffsetDateTime;

/** One row of the inspections table. */
public class Inspection {

    private Long inspectionId;
    private String inspectionCode;
    private Integer roomNo;
    private Boolean missingTowels;
    private Boolean missingToiletries;
    private Boolean damagedBedsheet;
    private Boolean minibarRefill;
    private Boolean maintenanceIssue;
    private String remarks;
    private Long inspectedBy;
    private OffsetDateTime inspectedAt;

    public Long getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public String getInspectionCode() {
        return inspectionCode;
    }

    public void setInspectionCode(String inspectionCode) {
        this.inspectionCode = inspectionCode;
    }

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public Boolean getMissingTowels() {
        return missingTowels;
    }

    public void setMissingTowels(Boolean missingTowels) {
        this.missingTowels = missingTowels;
    }

    public Boolean getMissingToiletries() {
        return missingToiletries;
    }

    public void setMissingToiletries(Boolean missingToiletries) {
        this.missingToiletries = missingToiletries;
    }

    public Boolean getDamagedBedsheet() {
        return damagedBedsheet;
    }

    public void setDamagedBedsheet(Boolean damagedBedsheet) {
        this.damagedBedsheet = damagedBedsheet;
    }

    public Boolean getMinibarRefill() {
        return minibarRefill;
    }

    public void setMinibarRefill(Boolean minibarRefill) {
        this.minibarRefill = minibarRefill;
    }

    public Boolean getMaintenanceIssue() {
        return maintenanceIssue;
    }

    public void setMaintenanceIssue(Boolean maintenanceIssue) {
        this.maintenanceIssue = maintenanceIssue;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Long getInspectedBy() {
        return inspectedBy;
    }

    public void setInspectedBy(Long inspectedBy) {
        this.inspectedBy = inspectedBy;
    }

    public OffsetDateTime getInspectedAt() {
        return inspectedAt;
    }

    public void setInspectedAt(OffsetDateTime inspectedAt) {
        this.inspectedAt = inspectedAt;
    }

    public String toString() {
        return "Inspection{"
                + "inspectionId=" + inspectionId
                + ", inspectionCode=" + inspectionCode
                + ", roomNo=" + roomNo
                + ", missingTowels=" + missingTowels
                + ", missingToiletries=" + missingToiletries
                + ", damagedBedsheet=" + damagedBedsheet
                + ", minibarRefill=" + minibarRefill
                + ", maintenanceIssue=" + maintenanceIssue
                + ", remarks=" + remarks
                + ", inspectedBy=" + inspectedBy
                + ", inspectedAt=" + inspectedAt
                + "}";
    }
}
