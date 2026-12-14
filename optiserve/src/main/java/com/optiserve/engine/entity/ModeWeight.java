package com.optiserve.engine.entity;

/** One row of the mode_weights table. */
public class ModeWeight {

    private EngineMode mode;
    private Short skillPct;
    private Short floorProximityPct;
    private Short pendingWorkloadPct;
    private Short shiftBufferPct;
    private Short roomPriorityPct;

    public EngineMode getMode() {
        return mode;
    }

    public void setMode(EngineMode mode) {
        this.mode = mode;
    }

    public Short getSkillPct() {
        return skillPct;
    }

    public void setSkillPct(Short skillPct) {
        this.skillPct = skillPct;
    }

    public Short getFloorProximityPct() {
        return floorProximityPct;
    }

    public void setFloorProximityPct(Short floorProximityPct) {
        this.floorProximityPct = floorProximityPct;
    }

    public Short getPendingWorkloadPct() {
        return pendingWorkloadPct;
    }

    public void setPendingWorkloadPct(Short pendingWorkloadPct) {
        this.pendingWorkloadPct = pendingWorkloadPct;
    }

    public Short getShiftBufferPct() {
        return shiftBufferPct;
    }

    public void setShiftBufferPct(Short shiftBufferPct) {
        this.shiftBufferPct = shiftBufferPct;
    }

    public Short getRoomPriorityPct() {
        return roomPriorityPct;
    }

    public void setRoomPriorityPct(Short roomPriorityPct) {
        this.roomPriorityPct = roomPriorityPct;
    }

    public String toString() {
        return "ModeWeight{"
                + "mode=" + mode
                + ", skillPct=" + skillPct
                + ", floorProximityPct=" + floorProximityPct
                + ", pendingWorkloadPct=" + pendingWorkloadPct
                + ", shiftBufferPct=" + shiftBufferPct
                + ", roomPriorityPct=" + roomPriorityPct
                + "}";
    }
}
