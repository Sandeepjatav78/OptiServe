package com.optiserve.auth.bo.impl;

import com.optiserve.auth.bo.Session;
import com.optiserve.auth.dao.UserDao;
import com.optiserve.auth.dao.UserFloorDao;
import com.optiserve.auth.entity.Role;
import com.optiserve.auth.entity.User;
import com.optiserve.auth.entity.UserFloor;
import com.optiserve.common.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AuthBOImplTest {

    private final UserDao userDao = mock(UserDao.class);
    private final UserFloorDao userFloorDao = mock(UserFloorDao.class);
    private final AuthBOImpl authBO = new AuthBOImpl(userDao, userFloorDao);

    private User user(Role role, boolean active, String hash) {
        User user = new User();
        user.setUserId(5L);
        user.setUsername("meera");
        user.setFullName("Meera Iyer");
        user.setRole(role);
        user.setIsActive(active);
        user.setPasswordHash(hash);
        when(userDao.findByUsername("meera")).thenReturn(Optional.of(user));
        return user;
    }

    private String hashOf(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(4));
    }

    @Test
    void correctLoginReturnsTheSessionWithFloors() {
        user(Role.FLOOR_SUPERVISOR, true, hashOf("Admin@123"));
        UserFloor second = new UserFloor();
        second.setFloorNo((short) 4);
        UserFloor first = new UserFloor();
        first.setFloorNo((short) 3);
        when(userFloorDao.findByUser(5L)).thenReturn(List.of(second, first));

        Session session = authBO.login("  Meera ", "Admin@123");

        assertEquals("Meera Iyer", session.fullName());
        assertEquals(Role.FLOOR_SUPERVISOR, session.role());
        assertEquals("Floor Supervisor", session.roleLabel());
        assertEquals(List.of((short) 3, (short) 4), session.floors());
    }

    @Test
    void wrongPasswordIsRefused() {
        user(Role.RECEPTIONIST, true, hashOf("Admin@123"));

        AuthenticationException e = assertThrows(AuthenticationException.class, () -> authBO.login("meera", "Wrong@123"));

        assertEquals("Invalid username or password", e.getMessage());
    }

    @Test
    void unknownUserGetsTheSameMessageAsAWrongPassword() {
        when(userDao.findByUsername("nobody")).thenReturn(Optional.empty());

        AuthenticationException e = assertThrows(AuthenticationException.class, () -> authBO.login("nobody", "Admin@123"));

        assertEquals("Invalid username or password", e.getMessage());
    }

    @Test
    void deactivatedAccountIsRefused() {
        user(Role.RECEPTIONIST, false, hashOf("Admin@123"));

        AuthenticationException e = assertThrows(AuthenticationException.class, () -> authBO.login("meera", "Admin@123"));

        assertEquals("This account is deactivated. Please contact the Super Admin.", e.getMessage());
    }

    @Test
    void aStoredValueThatIsNotABcryptHashIsRefusedWithoutCrashing() {
        user(Role.RECEPTIONIST, true, "not-a-hash");

        assertThrows(AuthenticationException.class, () -> authBO.login("meera", "Admin@123"));
    }

    @Test
    void badInputIsRefusedBeforeTheDatabaseIsAsked() {
        AuthenticationException e = assertThrows(AuthenticationException.class, () -> authBO.login("meera", "abc"));

        assertEquals("Minimum 6 characters required", e.getMessage());
        verifyNoInteractions(userDao);
    }
}
