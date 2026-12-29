package com.optiserve.console.menu;

import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.common.util.Validation;
import com.optiserve.staff.dao.AttendanceDao;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.dao.EmployeeSkillDao;
import com.optiserve.staff.dao.ShiftDao;
import com.optiserve.staff.dao.SkillDao;
import com.optiserve.staff.entity.Attendance;
import com.optiserve.staff.entity.AttendanceStatus;
import com.optiserve.staff.entity.Designation;
import com.optiserve.staff.entity.Employee;
import com.optiserve.staff.entity.EmployeeSkill;
import com.optiserve.staff.entity.Shift;
import com.optiserve.staff.entity.Skill;
import com.optiserve.staff.entity.SkillLevel;

import java.util.List;

/** Console menu for the Staff tables. */
public class StaffMenu {

    private final ShiftDao shiftDao;
    private final SkillDao skillDao;
    private final EmployeeDao employeeDao;
    private final EmployeeSkillDao employeeSkillDao;
    private final AttendanceDao attendanceDao;

    public StaffMenu(ShiftDao shiftDao, SkillDao skillDao, EmployeeDao employeeDao, EmployeeSkillDao employeeSkillDao, AttendanceDao attendanceDao) {
        this.shiftDao = shiftDao;
        this.skillDao = skillDao;
        this.employeeDao = employeeDao;
        this.employeeSkillDao = employeeSkillDao;
        this.attendanceDao = attendanceDao;
    }

    public void show() {
        new Menu("Staff")
                .add("Shifts", this::shiftMenu)
                .add("Skills", this::skillMenu)
                .add("Employees", this::employeeMenu)
                .add("Employee Skills", this::employeeSkillMenu)
                .add("Attendance", this::attendanceMenu)
                .show();
    }

    public void shiftMenu() {
        CrudMenu.create("Shifts", shiftDao, this::printShifts,
                        () -> ConsoleInput.readLong("shift id", true, null),
                        Shift::new, this::readShift)
                .add("Find by name", () -> MenuSupport.showOne(shiftDao.findByName(ConsoleInput.readString("name", true, null)), this::printShifts))
                .show();
    }

    private Shift readShift(Shift row) {
        row.setName(ConsoleInput.readString("name", true, row.getName()));
        row.setStartTime(ConsoleInput.readTime("start time", true, row.getStartTime()));
        row.setEndTime(ConsoleInput.readTime("end time", true, row.getEndTime()));
        return row;
    }

    private void printShifts(List<Shift> rows) {
        TablePrinter.print(
                new String[] {"shift_id", "name", "start_time", "end_time"},
                rows,
                r -> new Object[] {r.getShiftId(), r.getName(), r.getStartTime(), r.getEndTime()});
    }

    public void skillMenu() {
        CrudMenu.create("Skills", skillDao, this::printSkills,
                        () -> ConsoleInput.readLong("skill id", true, null),
                        Skill::new, this::readSkill)
                .add("Find by name", () -> MenuSupport.showOne(skillDao.findByName(ConsoleInput.readString("name", true, null)), this::printSkills))
                .show();
    }

    private Skill readSkill(Skill row) {
        row.setName(ConsoleInput.readString("name", true, row.getName()));
        return row;
    }

    private void printSkills(List<Skill> rows) {
        TablePrinter.print(
                new String[] {"skill_id", "name"},
                rows,
                r -> new Object[] {r.getSkillId(), r.getName()});
    }

    public void employeeMenu() {
        CrudMenu.create("Employees", employeeDao, this::printEmployees,
                        () -> ConsoleInput.readLong("employee id", true, null),
                        Employee::new, this::readEmployee)
                .add("Find by employee code", () -> MenuSupport.showOne(employeeDao.findByEmpCode(ConsoleInput.readString("emp code", true, null)), this::printEmployees))
                .add("Find by shift", () -> printEmployees(employeeDao.findByShift(ConsoleInput.readLong("shift id", true, null))))
                .add("Find by home floor", () -> printEmployees(employeeDao.findByHomeFloor(ConsoleInput.readShort("home floor", true, null))))
                .add("Update current floor", () -> MenuSupport.showChanged(employeeDao.updateCurrentFloor(ConsoleInput.readLong("employee id", true, null), ConsoleInput.readShort("current floor", true, null))))
                .show();
    }

    private Employee readEmployee(Employee row) {
        row.setFullName(ConsoleInput.readString("full name", true, row.getFullName(), Validation::name));
        row.setEmail(ConsoleInput.readString("email", true, row.getEmail(), Validation::email));
        row.setPhone(ConsoleInput.readString("phone", true, row.getPhone(), Validation::phone));
        row.setDesignation(ConsoleInput.readEnum("designation", true, row.getDesignation(), Designation.class));
        row.setShiftId(ConsoleInput.readLong("shift id", true, row.getShiftId()));
        row.setHomeFloor(ConsoleInput.readShort("home floor", true, row.getHomeFloor()));
        row.setCurrentFloor(ConsoleInput.readShort("current floor", false, row.getCurrentFloor()));
        row.setIsActive(ConsoleInput.readBoolean("is active", false, row.getIsActive()));
        return row;
    }

    private void printEmployees(List<Employee> rows) {
        TablePrinter.print(
                new String[] {"employee_id", "emp_code", "full_name", "email", "phone", "designation", "shift_id", "home_floor", "current_floor", "is_active", "created_at"},
                rows,
                r -> new Object[] {r.getEmployeeId(), r.getEmpCode(), r.getFullName(), r.getEmail(), r.getPhone(), r.getDesignation(), r.getShiftId(), r.getHomeFloor(), r.getCurrentFloor(), r.getIsActive(), r.getCreatedAt()});
    }

    public void employeeSkillMenu() {
        new Menu("Employee Skills")
                .add("List all", () -> printEmployeeSkills(employeeSkillDao.findAll()))
                .add("Find by id", () -> MenuSupport.showOne(employeeSkillDao.findById(
                        ConsoleInput.readLong("employee id", true, null),
                        ConsoleInput.readLong("skill id", true, null)), this::printEmployeeSkills))
                .add("Add", () -> printEmployeeSkills(List.of(employeeSkillDao.insert(readEmployeeSkill(new EmployeeSkill(), true)))))
                .add("Update", this::updateEmployeeSkill)
                .add("Delete", () -> MenuSupport.showChanged(employeeSkillDao.deleteById(
                        ConsoleInput.readLong("employee id", true, null),
                        ConsoleInput.readLong("skill id", true, null))))
                .add("Count", () -> MenuSupport.showCount(employeeSkillDao.count()))
                .add("Find by employee", () -> printEmployeeSkills(employeeSkillDao.findByEmployee(ConsoleInput.readLong("employee id", true, null))))
                .add("Find by skill", () -> printEmployeeSkills(employeeSkillDao.findBySkill(ConsoleInput.readLong("skill id", true, null))))
                .show();
    }

    private void updateEmployeeSkill() {
        Long employeeId = ConsoleInput.readLong("employee id", true, null);
        Long skillId = ConsoleInput.readLong("skill id", true, null);
        employeeSkillDao.findById(employeeId, skillId).ifPresentOrElse(
                row -> MenuSupport.showChanged(employeeSkillDao.update(readEmployeeSkill(row, false))),
                MenuSupport::notFound);
    }

    private EmployeeSkill readEmployeeSkill(EmployeeSkill row, boolean isNew) {
        if (isNew) {
            row.setEmployeeId(ConsoleInput.readLong("employee id", true, row.getEmployeeId()));
        }
        if (isNew) {
            row.setSkillId(ConsoleInput.readLong("skill id", true, row.getSkillId()));
        }
        row.setSkillLevel(ConsoleInput.readEnum("skill level", true, row.getSkillLevel(), SkillLevel.class));
        return row;
    }

    private void printEmployeeSkills(List<EmployeeSkill> rows) {
        TablePrinter.print(
                new String[] {"employee_id", "skill_id", "skill_level"},
                rows,
                r -> new Object[] {r.getEmployeeId(), r.getSkillId(), r.getSkillLevel()});
    }

    public void attendanceMenu() {
        CrudMenu.create("Attendance", attendanceDao, this::printAttendance,
                        () -> ConsoleInput.readLong("attendance id", true, null),
                        Attendance::new, this::readAttendance)
                .add("Find by date", () -> printAttendance(attendanceDao.findByDate(ConsoleInput.readDate("att date", true, null))))
                .add("Find by employee", () -> printAttendance(attendanceDao.findByEmployee(ConsoleInput.readLong("employee id", true, null))))
                .add("Mark all active employees PRESENT today", this::markAllPresentToday)
                .show();
    }

    /** The engine only assigns employees who are PRESENT today, so this is the first step of every day. */
    private void markAllPresentToday() {
        java.time.LocalDate today = java.time.LocalDate.now();
        java.util.Set<Long> alreadyMarked = new java.util.HashSet<>();
        for (Attendance row : attendanceDao.findByDate(today)) {
            alreadyMarked.add(row.getEmployeeId());
        }
        int added = 0;
        for (com.optiserve.staff.entity.Employee employee : employeeDao.findAll()) {
            if (Boolean.TRUE.equals(employee.getIsActive()) && !alreadyMarked.contains(employee.getEmployeeId())) {
                Attendance row = new Attendance();
                row.setEmployeeId(employee.getEmployeeId());
                row.setAttDate(today);
                row.setStatus(AttendanceStatus.PRESENT);
                attendanceDao.insert(row);
                added++;
            }
        }
        System.out.println(added + " employee(s) marked PRESENT for " + today
                + " (" + alreadyMarked.size() + " already had a row for today and were not changed).");
    }

    private Attendance readAttendance(Attendance row) {
        row.setEmployeeId(ConsoleInput.readLong("employee id", true, row.getEmployeeId()));
        row.setAttDate(ConsoleInput.readDate("att date", true, row.getAttDate()));
        row.setStatus(ConsoleInput.readEnum("status", true, row.getStatus(), AttendanceStatus.class));
        row.setMarkedBy(ConsoleInput.readLong("marked by", false, row.getMarkedBy()));
        return row;
    }

    private void printAttendance(List<Attendance> rows) {
        TablePrinter.print(
                new String[] {"attendance_id", "employee_id", "att_date", "status", "marked_by", "marked_at"},
                rows,
                r -> new Object[] {r.getAttendanceId(), r.getEmployeeId(), r.getAttDate(), r.getStatus(), r.getMarkedBy(), r.getMarkedAt()});
    }
}
