package com.optiserve.auth.dao;

import com.optiserve.auth.entity.Role;
import com.optiserve.auth.entity.User;
import com.optiserve.common.dao.CrudDao;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for the users table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface UserDao extends CrudDao<User, Long> {

    /** Find by username. */
    Optional<User> findByUsername(String username);

    /** Find by role. */
    List<User> findByRole(Role role);

    /** Activate / deactivate. */
    boolean setActive(Long userId, Boolean active);
}
