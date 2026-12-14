package com.optiserve.frontdesk.entity;

/** One row of the rooms table. */
public class Room {

    private Integer roomNo;
    private Short floorNo;
    private RoomType roomType;
    private RoomStatus status;

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public Short getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Short floorNo) {
        this.floorNo = floorNo;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public String toString() {
        return "Room{"
                + "roomNo=" + roomNo
                + ", floorNo=" + floorNo
                + ", roomType=" + roomType
                + ", status=" + status
                + "}";
    }
}
