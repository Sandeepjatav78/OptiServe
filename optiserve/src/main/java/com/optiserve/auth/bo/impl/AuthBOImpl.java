package com.optiserve.auth.bo.impl;

import com.optiserve.auth.bo.AuthBO;
import com.optiserve.auth.bo.Session;
import com.optiserve.auth.dao.UserDao;
import com.optiserve.auth.dao.UserFloorDao;
import com.optiserve.auth.entity.User;
import com.optiserve.auth.entity.UserFloor;
import com.optiserve.common.exception.AuthenticationException;
import com.optiserve.common.util.Validation;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Comparator;
import java.util.List;

/** Login steps: check the input, find the user, compare the password with its BCrypt hash, check the account is active. */
public class AuthBOImpl implements AuthBO {

    private static final String WRONG_LOGIN = "Invalid username or password";

    private final UserDao userDao;
    private final UserFloorDao userFloorDao;

    public AuthBOImpl(UserDao userDao, UserFloorDao userFloorDao) {
        this.userDao = userDao;
        this.userFloorDao = userFloorDao;
    }

    public Session login(String username, String password) {
        String problem = Validation.loginUsername(username);
        if (problem.isEmpty()) {
            problem = Validation.password(password);
        }
        if (!problem.isEmpty()) {
            throw new AuthenticationException(problem);
        }

        User user = userDao.findByUsername(username.trim().toLowerCase())
                .filter(found -> passwordMatches(password, found.getPasswordHash()))
                .orElseThrow(() -> new AuthenticationException(WRONG_LOGIN));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new AuthenticationException("This account is deactivated. Please contact the Super Admin.");
        }
        return new Session(user.getUserId(), user.getUsername(), user.getFullName(), user.getRole(), floorsOf(user));
    }

    private boolean passwordMatches(String password, String hash) {
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false;                                  // the stored value is not a valid BCrypt hash
        }
    }

    private List<Short> floorsOf(User user) {
        return userFloorDao.findByUser(user.getUserId()).stream()
                .map(UserFloor::getFloorNo)
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
