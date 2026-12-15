package com.optiserve.console.menu;

import com.optiserve.auth.dao.UserDao;
import com.optiserve.auth.dao.UserFloorDao;
import com.optiserve.auth.entity.Role;
import com.optiserve.auth.entity.User;
import com.optiserve.auth.entity.UserFloor;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.common.util.Validation;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

/** Console menu for the Auth tables. */
public class AuthMenu {

    private final UserDao userDao;
    private final UserFloorDao userFloorDao;

    public AuthMenu(UserDao userDao, UserFloorDao userFloorDao) {
        this.userDao = userDao;
        this.userFloorDao = userFloorDao;
    }

    public void show() {
        new Menu("Auth")
                .add("Users", this::userMenu)
                .add("User Floors", this::userFloorMenu)
                .show();
    }

    public void userMenu() {
        CrudMenu.create("Users", userDao, this::printUsers,
                        () -> ConsoleInput.readLong("user id", true, null),
                        User::new, this::readUser)
                .add("Find by username", () -> MenuSupport.showOne(userDao.findByUsername(ConsoleInput.readString("username", true, null)), this::printUsers))
                .add("Find by role", () -> printUsers(userDao.findByRole(ConsoleInput.readEnum("role", true, null, Role.class))))
                .add("Activate / deactivate", () -> MenuSupport.showChanged(userDao.setActive(ConsoleInput.readLong("user id", true, null), ConsoleInput.readBoolean("active", true, null))))
                .show();
    }

    private User readUser(User row) {
        row.setUsername(ConsoleInput.readString("username", true, row.getUsername(), value -> checkUsername(value, row)));
        row.setFullName(ConsoleInput.readString("full name", true, row.getFullName(), Validation::name));
        row.setEmail(ConsoleInput.readString("email", true, row.getEmail(), Validation::email));
        row.setPhone(ConsoleInput.readString("phone", true, row.getPhone(), Validation::phone));
        readPassword(row);
        row.setRole(ConsoleInput.readEnum("role", true, row.getRole(), Role.class));
        row.setIsActive(ConsoleInput.readBoolean("is active", false, row.getIsActive()));
        return row;
    }

    /** Same rule as the demo: 3-20 lowercase characters, and not used by another user. */
    private String checkUsername(String value, User row) {
        String problem = Validation.username(value);
        if (!problem.isEmpty()) {
            return problem;
        }
        boolean taken = userDao.findByUsername(value.trim())
                .filter(other -> !other.getUserId().equals(row.getUserId()))
                .isPresent();
        return taken ? "Username already exists" : "";
    }

    /** Only the BCrypt hash is saved; the password itself never reaches the database. */
    private void readPassword(User row) {
        String hint = row.getPasswordHash() == null ? "password" : "new password (Enter = keep)";
        String password = ConsoleInput.readString(hint, row.getPasswordHash() == null, null, Validation::password);
        if (password != null) {
            row.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        }
    }

    private void printUsers(List<User> rows) {
        TablePrinter.print(
                new String[] {"user_id", "username", "full_name", "email", "phone", "role", "is_active", "created_at", "updated_at"},
                rows,
                r -> new Object[] {r.getUserId(), r.getUsername(), r.getFullName(), r.getEmail(), r.getPhone(), r.getRole(), r.getIsActive(), r.getCreatedAt(), r.getUpdatedAt()});
    }

    public void userFloorMenu() {
        new Menu("User Floors")
                .add("List all", () -> printUserFloors(userFloorDao.findAll()))
                .add("Find by id", () -> MenuSupport.showOne(userFloorDao.findById(
                        ConsoleInput.readLong("user id", true, null),
                        ConsoleInput.readShort("floor no", true, null)), this::printUserFloors))
                .add("Add", () -> printUserFloors(List.of(userFloorDao.insert(readUserFloor(new UserFloor(), true)))))
                .add("Update", this::updateUserFloor)
                .add("Delete", () -> MenuSupport.showChanged(userFloorDao.deleteById(
                        ConsoleInput.readLong("user id", true, null),
                        ConsoleInput.readShort("floor no", true, null))))
                .add("Count", () -> MenuSupport.showCount(userFloorDao.count()))
                .add("Find by user", () -> printUserFloors(userFloorDao.findByUser(ConsoleInput.readLong("user id", true, null))))
                .add("Delete all floors of a user", () -> MenuSupport.showCount(userFloorDao.deleteAllForUser(ConsoleInput.readLong("user id", true, null))))
                .show();
    }

    private void updateUserFloor() {
        MenuSupport.showChanged(userFloorDao.update(
                ConsoleInput.readLong("user id", true, null),
                ConsoleInput.readShort("current floor no", true, null),
                ConsoleInput.readShort("new floor no", true, null)));
    }

    private UserFloor readUserFloor(UserFloor row, boolean isNew) {
        if (isNew) {
            row.setUserId(ConsoleInput.readLong("user id", true, row.getUserId()));
        }
        if (isNew) {
            row.setFloorNo(ConsoleInput.readShort("floor no", true, row.getFloorNo()));
        }
        return row;
    }

    private void printUserFloors(List<UserFloor> rows) {
        TablePrinter.print(
                new String[] {"user_id", "floor_no"},
                rows,
                r -> new Object[] {r.getUserId(), r.getFloorNo()});
    }
}
