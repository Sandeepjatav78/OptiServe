package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;

import java.util.List;

/** Database operations for the rooms table. */
public interface RoomDao extends CrudDao<Room, Integer> {

    List<Room> findByFloor(Short floorNo);

    List<Room> findByStatus(RoomStatus status);

    boolean updateStatus(Integer roomNo, RoomStatus status);
}
