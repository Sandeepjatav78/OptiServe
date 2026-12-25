package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;

import java.util.List;

/**
 * Database operations for the rooms table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface RoomDao extends CrudDao<Room, Integer> {

    /** Find by floor. */
    List<Room> findByFloor(Short floorNo);

    /** Find by status. */
    List<Room> findByStatus(RoomStatus status);

    /** Update status. */
    boolean updateStatus(Integer roomNo, RoomStatus status);
}
