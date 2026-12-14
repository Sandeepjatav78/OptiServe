package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Guest;

import java.util.Optional;

/** Database operations for the guests table. */
public interface GuestDao extends CrudDao<Guest, Long> {

    Optional<Guest> findByMobile(String mobile);
}
