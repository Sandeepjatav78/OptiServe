package com.optiserve.auth.dao;

import com.optiserve.auth.entity.Role;
import com.optiserve.auth.entity.User;
import com.optiserve.common.dao.CrudDao;

import java.util.List;
import java.util.Optional;

/** Database operations for the users table. */
public interface UserDao extends CrudDao<User, Long> {

    Optional<User> findByUsername(String username);

    List<User> findByRole(Role role);

    boolean setActive(Long userId, Boolean active);
}
