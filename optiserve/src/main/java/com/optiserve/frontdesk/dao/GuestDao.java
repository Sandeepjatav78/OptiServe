package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Guest;

import java.util.Optional;

/**
 * Database operations for the guests table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface GuestDao extends CrudDao<Guest, Long> {

    /** Find by mobile. */
    Optional<Guest> findByMobile(String mobile);
}
