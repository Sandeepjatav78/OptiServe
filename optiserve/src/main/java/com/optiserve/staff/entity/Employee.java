package com.optiserve.staff.entity;

import java.time.OffsetDateTime;

/** One row of the employees table. */
public class Employee {

    private Long employeeId;
    private String empCode;
    private String fullName;
    private String email;
    private String phone;
    private Designation designation;
    private Long shiftId;
    private Short homeFloor;
    private Short currentFloor;
    private Boolean isActive;
    private OffsetDateTime createdAt;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmpCode() {
        return empCode;
    }

    public void setEmpCode(String empCode) {
        this.empCode = empCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Designation getDesignation() {
        return designation;
    }

    public void setDesignation(Designation designation) {
        this.designation = designation;
    }

    public Long getShiftId() {
        return shiftId;
    }

    public void setShiftId(Long shiftId) {
        this.shiftId = shiftId;
    }

    public Short getHomeFloor() {
        return homeFloor;
    }

    public void setHomeFloor(Short homeFloor) {
        this.homeFloor = homeFloor;
    }

    public Short getCurrentFloor() {
        return currentFloor;
    }

    public void setCurrentFloor(Short currentFloor) {
        this.currentFloor = currentFloor;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String toString() {
        return "Employee{"
                + "employeeId=" + employeeId
                + ", empCode=" + empCode
                + ", fullName=" + fullName
                + ", email=" + email
                + ", phone=" + phone
                + ", designation=" + designation
                + ", shiftId=" + shiftId
                + ", homeFloor=" + homeFloor
                + ", currentFloor=" + currentFloor
                + ", isActive=" + isActive
                + ", createdAt=" + createdAt
                + "}";
    }
}
