package com.optiserve.auth.entity;

/** One row of the user_floors table. */
public class UserFloor {

    private Long userId;
    private Short floorNo;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Short getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Short floorNo) {
        this.floorNo = floorNo;
    }

    public String toString() {
        return "UserFloor{"
                + "userId=" + userId
                + ", floorNo=" + floorNo
                + "}";
    }
}
