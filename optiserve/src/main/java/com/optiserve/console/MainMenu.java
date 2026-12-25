package com.optiserve.console;

import com.optiserve.auth.bo.Session;
import com.optiserve.auth.bo.impl.AuthBOImpl;
import com.optiserve.auth.dao.impl.UserDaoImpl;
import com.optiserve.auth.dao.impl.UserFloorDaoImpl;
import com.optiserve.auth.entity.Role;
import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.console.menu.AuthMenu;
import com.optiserve.console.menu.ControlRoomMenu;
import com.optiserve.console.menu.EngineMenu;
import com.optiserve.console.menu.FrontDeskMenu;
import com.optiserve.console.menu.InventoryMenu;
import com.optiserve.console.menu.LoginMenu;
import com.optiserve.console.menu.Menu;
import com.optiserve.console.menu.NotificationMenu;
import com.optiserve.console.menu.StaffMenu;
import com.optiserve.console.menu.TaskMenu;
import com.optiserve.controlroom.dao.impl.EnergyReadingDaoImpl;
import com.optiserve.controlroom.dao.impl.MaintenanceRequestDaoImpl;
import com.optiserve.engine.dao.impl.AssignmentDaoImpl;
import com.optiserve.engine.dao.impl.AssignmentScoreDaoImpl;
import com.optiserve.engine.dao.impl.EngineSettingDaoImpl;
import com.optiserve.engine.dao.impl.ModeWeightDaoImpl;
import com.optiserve.frontdesk.dao.impl.BookingDaoImpl;
import com.optiserve.frontdesk.dao.impl.GuestDaoImpl;
import com.optiserve.frontdesk.dao.impl.InspectionDaoImpl;
import com.optiserve.frontdesk.dao.impl.RoomDaoImpl;
import com.optiserve.frontdesk.dao.impl.ServiceRequestDaoImpl;
import com.optiserve.inventory.dao.impl.FloorStockDaoImpl;
import com.optiserve.inventory.dao.impl.InternalRequestDaoImpl;
import com.optiserve.inventory.dao.impl.ItemDaoImpl;
import com.optiserve.inventory.dao.impl.VendorDaoImpl;
import com.optiserve.inventory.dao.impl.VendorOrderDaoImpl;
import com.optiserve.notification.dao.impl.NotificationDaoImpl;
import com.optiserve.staff.dao.impl.AttendanceDaoImpl;
import com.optiserve.staff.dao.impl.EmployeeDaoImpl;
import com.optiserve.staff.dao.impl.EmployeeSkillDaoImpl;
import com.optiserve.staff.dao.impl.ShiftDaoImpl;
import com.optiserve.staff.dao.impl.SkillDaoImpl;
import com.optiserve.task.dao.impl.EscalationDaoImpl;
import com.optiserve.task.dao.impl.TaskDaoImpl;
import com.optiserve.task.dao.impl.TaskHistoryDaoImpl;
import com.optiserve.task.dao.impl.TaskTemplateDaoImpl;
import com.optiserve.task.dao.impl.TemplateSkillDaoImpl;

/**
 * The first menu: the user logs in, then sees the options of their role.
 * All DAO objects are created here and passed to the menus.
 */
public class MainMenu {

    private final AuthMenu auth;
    private final StaffMenu staff;
    private final TaskMenu task;
    private final EngineMenu engine;
    private final FrontDeskMenu frontdesk;
    private final InventoryMenu inventory;
    private final ControlRoomMenu controlroom;
    private final NotificationMenu notification;
    private final LoginMenu login;

    public MainMenu(ConnectionProvider connections) {
        UserDaoImpl userDao = new UserDaoImpl(connections);
        UserFloorDaoImpl userFloorDao = new UserFloorDaoImpl(connections);
        auth = new AuthMenu(userDao, userFloorDao);
        staff = new StaffMenu(
                new ShiftDaoImpl(connections),
                new SkillDaoImpl(connections),
                new EmployeeDaoImpl(connections),
                new EmployeeSkillDaoImpl(connections),
                new AttendanceDaoImpl(connections));
        task = new TaskMenu(
                new TaskTemplateDaoImpl(connections),
                new TemplateSkillDaoImpl(connections),
                new TaskDaoImpl(connections),
                new TaskHistoryDaoImpl(connections),
                new EscalationDaoImpl(connections));
        engine = new EngineMenu(
                new ModeWeightDaoImpl(connections),
                new EngineSettingDaoImpl(connections),
                new AssignmentDaoImpl(connections),
                new AssignmentScoreDaoImpl(connections));
        frontdesk = new FrontDeskMenu(
                new RoomDaoImpl(connections),
                new GuestDaoImpl(connections),
                new BookingDaoImpl(connections),
                new ServiceRequestDaoImpl(connections),
                new InspectionDaoImpl(connections));
        inventory = new InventoryMenu(
                new VendorDaoImpl(connections),
                new ItemDaoImpl(connections),
                new FloorStockDaoImpl(connections),
                new InternalRequestDaoImpl(connections),
                new VendorOrderDaoImpl(connections));
        controlroom = new ControlRoomMenu(
                new EnergyReadingDaoImpl(connections),
                new MaintenanceRequestDaoImpl(connections));
        notification = new NotificationMenu(
                new NotificationDaoImpl(connections));

        login = new LoginMenu(new AuthBOImpl(userDao, userFloorDao));
    }

    /** Start menu. Nothing else can be reached before a successful login. */
    public void show() {
        new Menu("OptiServe")
                .add("Login", () -> login.show().ifPresent(this::showRoleMenu))
                .exitLabel("Exit")
                .show();
    }

    private void showRoleMenu(Session session) {
        Menu menu = new Menu("OptiServe - " + session.fullName() + " (" + session.roleLabel() + ")")
                .exitLabel("Logout");
        addOptionsOf(session.role(), menu);
        menu.show();
        System.out.println("Logged out.");
    }

    /**
     * What each role can open, the same as the menu of the HTML/JS demo (navigation.js).
     * Every role also has Notifications (the bell of the demo).
     * Analytics and the dashboards of the demo are not built yet.
     */
    private void addOptionsOf(Role role, Menu menu) {
        switch (role) {
            case SUPER_ADMIN -> menu
                    .add("User Management", auth::show)
                    .add("Task Templates", task::taskTemplateMenu)
                    .add("Template Skills", task::templateSkillMenu)
                    .add("Assignments", engine::assignmentMenu)
                    .add("Assignment Mode", engine::engineSettingMenu);
            case STAFF_MANAGER -> menu
                    .add("Employee Management", staff::employeeMenu)
                    .add("Employee Skills", staff::employeeSkillMenu)
                    .add("Shift Schedule", staff::shiftMenu)
                    .add("Attendance", staff::attendanceMenu)
                    .add("Assignments", engine::assignmentMenu)
                    .add("Assignment Mode", engine::engineSettingMenu);
            case RECEPTIONIST -> menu
                    .add("Guests", frontdesk::guestMenu)
                    .add("Check-In / Check-Out (bookings)", frontdesk::bookingMenu)
                    .add("Service Requests", frontdesk::serviceRequestMenu)
                    .add("Room Status", frontdesk::roomMenu);
            case FLOOR_SUPERVISOR -> menu
                    .add("Tasks", task::taskMenu)
                    .add("Escalations", task::escalationMenu)
                    .add("Staff", staff::employeeMenu)
                    .add("Room Inspection", frontdesk::inspectionMenu)
                    .add("Floor Stock", inventory::floorStockMenu)
                    .add("Inventory Requests", inventory::internalRequestMenu);
            case INVENTORY_MANAGER -> menu
                    .add("Inventory Overview (items, low stock)", inventory::itemMenu)
                    .add("Floor Stock", inventory::floorStockMenu)
                    .add("Requests from floors", inventory::internalRequestMenu)
                    .add("Vendors", inventory::vendorMenu)
                    .add("Vendor Orders", inventory::vendorOrderMenu);
            case CONTROL_ROOM -> menu
                    .add("Energy Monitoring", controlroom::energyReadingMenu)
                    .add("Maintenance", controlroom::maintenanceRequestMenu);
        }
        menu.add("Notifications", notification::notificationMenu);
    }
}
