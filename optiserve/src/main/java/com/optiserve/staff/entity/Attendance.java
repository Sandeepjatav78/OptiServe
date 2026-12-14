package com.optiserve.staff.entity;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** One row of the attendance table. */
public class Attendance {

    private Long attendanceId;
    private Long employeeId;
    private LocalDate attDate;
    private AttendanceStatus status;
    private Long markedBy;
    private OffsetDateTime markedAt;

    public Long getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(Long attendanceId) {
        this.attendanceId = attendanceId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getAttDate() {
        return attDate;
    }

    public void setAttDate(LocalDate attDate) {
        this.attDate = attDate;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public Long getMarkedBy() {
        return markedBy;
    }

    public void setMarkedBy(Long markedBy) {
        this.markedBy = markedBy;
    }

    public OffsetDateTime getMarkedAt() {
        return markedAt;
    }

    public void setMarkedAt(OffsetDateTime markedAt) {
        this.markedAt = markedAt;
    }

    public String toString() {
        return "Attendance{"
                + "attendanceId=" + attendanceId
                + ", employeeId=" + employeeId
                + ", attDate=" + attDate
                + ", status=" + status
                + ", markedBy=" + markedBy
                + ", markedAt=" + markedAt
                + "}";
    }
}
