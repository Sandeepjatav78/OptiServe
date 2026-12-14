package com.optiserve.engine.entity;

/** One row of the assignment_scores table. */
public class AssignmentScore {

    private Long assignmentId;
    private Short skillScore;
    private Short floorProximityScore;
    private Short pendingWorkloadScore;
    private Short shiftBufferScore;
    private Short roomPriorityScore;

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Short getSkillScore() {
        return skillScore;
    }

    public void setSkillScore(Short skillScore) {
        this.skillScore = skillScore;
    }

    public Short getFloorProximityScore() {
        return floorProximityScore;
    }

    public void setFloorProximityScore(Short floorProximityScore) {
        this.floorProximityScore = floorProximityScore;
    }

    public Short getPendingWorkloadScore() {
        return pendingWorkloadScore;
    }

    public void setPendingWorkloadScore(Short pendingWorkloadScore) {
        this.pendingWorkloadScore = pendingWorkloadScore;
    }

    public Short getShiftBufferScore() {
        return shiftBufferScore;
    }

    public void setShiftBufferScore(Short shiftBufferScore) {
        this.shiftBufferScore = shiftBufferScore;
    }

    public Short getRoomPriorityScore() {
        return roomPriorityScore;
    }

    public void setRoomPriorityScore(Short roomPriorityScore) {
        this.roomPriorityScore = roomPriorityScore;
    }

    public String toString() {
        return "AssignmentScore{"
                + "assignmentId=" + assignmentId
                + ", skillScore=" + skillScore
                + ", floorProximityScore=" + floorProximityScore
                + ", pendingWorkloadScore=" + pendingWorkloadScore
                + ", shiftBufferScore=" + shiftBufferScore
                + ", roomPriorityScore=" + roomPriorityScore
                + "}";
    }
}
