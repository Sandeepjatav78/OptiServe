package com.optiserve.staff.entity;

import java.time.LocalTime;

/** One row of the shifts table. */
public class Shift {

    private Long shiftId;
    private String name;
    private LocalTime startTime;
    private LocalTime endTime;

    public Long getShiftId() {
        return shiftId;
    }

    public void setShiftId(Long shiftId) {
        this.shiftId = shiftId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String toString() {
        return "Shift{"
                + "shiftId=" + shiftId
                + ", name=" + name
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + "}";
    }
}
