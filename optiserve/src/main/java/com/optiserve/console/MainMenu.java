package com.optiserve.console;

import com.optiserve.auth.bo.Session;
import com.optiserve.auth.bo.impl.AuthBOImpl;
import com.optiserve.auth.dao.impl.UserDaoImpl;
import com.optiserve.auth.dao.impl.UserFloorDaoImpl;
import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.DbTransaction;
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
import com.optiserve.controlroom.bo.impl.EnergyBOImpl;
import com.optiserve.controlroom.bo.impl.MaintenanceBOImpl;
import com.optiserve.controlroom.dao.impl.EnergyReadingDaoImpl;
import com.optiserve.controlroom.dao.impl.MaintenanceRequestDaoImpl;
import com.optiserve.engine.bo.impl.AssignmentBOImpl;
import com.optiserve.engine.dao.impl.AssignmentDaoImpl;
import com.optiserve.engine.dao.impl.AssignmentScoreDaoImpl;
import com.optiserve.engine.dao.impl.EngineSettingDaoImpl;
import com.optiserve.engine.dao.impl.ModeWeightDaoImpl;
import com.optiserve.frontdesk.bo.impl.BookingBOImpl;
import com.optiserve.frontdesk.bo.impl.InspectionBOImpl;
import com.optiserve.frontdesk.bo.impl.ServiceRequestBOImpl;
import com.optiserve.frontdesk.dao.impl.BookingDaoImpl;
import com.optiserve.frontdesk.dao.impl.GuestDaoImpl;
import com.optiserve.frontdesk.dao.impl.InspectionDaoImpl;
import com.optiserve.frontdesk.dao.impl.RoomDaoImpl;
import com.optiserve.frontdesk.dao.impl.ServiceRequestDaoImpl;
import com.optiserve.inventory.bo.impl.InventoryRequestBOImpl;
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
import com.optiserve.task.bo.impl.TaskBOImpl;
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

    public MainMenu(ConnectionProvider connectionProvider) {
        // Every DAO uses this object for its connections, so a transaction can cover several DAO calls.
        DbTransaction transaction = new DbTransaction(connectionProvider);
        ConnectionProvider connections = transaction;

        UserDaoImpl userDao = new UserDaoImpl(connections);
        UserFloorDaoImpl userFloorDao = new UserFloorDaoImpl(connections);
        ShiftDaoImpl shiftDao = new ShiftDaoImpl(connections);
        SkillDaoImpl skillDao = new SkillDaoImpl(connections);
        EmployeeDaoImpl employeeDao = new EmployeeDaoImpl(connections);
        EmployeeSkillDaoImpl employeeSkillDao = new EmployeeSkillDaoImpl(connections);
        AttendanceDaoImpl attendanceDao = new AttendanceDaoImpl(connections);
        TaskTemplateDaoImpl taskTemplateDao = new TaskTemplateDaoImpl(connections);
        TemplateSkillDaoImpl templateSkillDao = new TemplateSkillDaoImpl(connections);
        TaskDaoImpl taskDao = new TaskDaoImpl(connections);
        TaskHistoryDaoImpl taskHistoryDao = new TaskHistoryDaoImpl(connections);
        EscalationDaoImpl escalationDao = new EscalationDaoImpl(connections);
        AssignmentDaoImpl assignmentDao = new AssignmentDaoImpl(connections);
        EngineSettingDaoImpl engineSettingDao = new EngineSettingDaoImpl(connections);
        RoomDaoImpl roomDao = new RoomDaoImpl(connections);
        GuestDaoImpl guestDao = new GuestDaoImpl(connections);
        BookingDaoImpl bookingDao = new BookingDaoImpl(connections);
        ServiceRequestDaoImpl serviceRequestDao = new ServiceRequestDaoImpl(connections);
        InspectionDaoImpl inspectionDao = new InspectionDaoImpl(connections);
        ItemDaoImpl itemDao = new ItemDaoImpl(connections);
        FloorStockDaoImpl floorStockDao = new FloorStockDaoImpl(connections);
        InternalRequestDaoImpl internalRequestDao = new InternalRequestDaoImpl(connections);
        EnergyReadingDaoImpl energyReadingDao = new EnergyReadingDaoImpl(connections);
        MaintenanceRequestDaoImpl maintenanceRequestDao = new MaintenanceRequestDaoImpl(connections);
        AssignmentScoreDaoImpl assignmentScoreDao = new AssignmentScoreDaoImpl(connections);
        ModeWeightDaoImpl modeWeightDao = new ModeWeightDaoImpl(connections);

        // Business objects (BO): the rules that join several DAOs
        AssignmentBOImpl assignmentBO = new AssignmentBOImpl(
                templateSkillDao, taskTemplateDao, taskDao, escalationDao, roomDao, employeeDao, employeeSkillDao,
                attendanceDao, shiftDao, assignmentDao, assignmentScoreDao, engineSettingDao, modeWeightDao);
        TaskBOImpl taskBO = new TaskBOImpl(transaction, taskDao, taskTemplateDao, taskHistoryDao, roomDao, employeeDao,
                escalationDao, assignmentBO);
        BookingBOImpl bookingBO = new BookingBOImpl(transaction, bookingDao, guestDao, roomDao, taskTemplateDao, taskBO);
        ServiceRequestBOImpl serviceRequestBO = new ServiceRequestBOImpl(
                transaction, serviceRequestDao, bookingDao, taskTemplateDao, taskBO);
        InspectionBOImpl inspectionBO = new InspectionBOImpl(transaction, inspectionDao, roomDao);
        InventoryRequestBOImpl inventoryRequestBO = new InventoryRequestBOImpl(
                transaction, internalRequestDao, itemDao, floorStockDao);
        MaintenanceBOImpl maintenanceBO = new MaintenanceBOImpl(
                transaction, maintenanceRequestDao, roomDao, taskTemplateDao, taskBO);
        EnergyBOImpl energyBO = new EnergyBOImpl(transaction, energyReadingDao, roomDao, taskTemplateDao, maintenanceBO);

        auth = new AuthMenu(userDao, userFloorDao);
        staff = new StaffMenu(shiftDao, skillDao, employeeDao, employeeSkillDao, attendanceDao);
        task = new TaskMenu(taskTemplateDao, templateSkillDao, taskDao, taskHistoryDao, escalationDao, taskBO,
                assignmentBO, employeeDao);
        engine = new EngineMenu(modeWeightDao, engineSettingDao, assignmentDao, assignmentScoreDao);
        frontdesk = new FrontDeskMenu(roomDao, guestDao, bookingDao, serviceRequestDao, inspectionDao,
                bookingBO, serviceRequestBO, inspectionBO);
        inventory = new InventoryMenu(
                new VendorDaoImpl(connections),
                itemDao,
                floorStockDao,
                internalRequestDao,
                new VendorOrderDaoImpl(connections),
                inventoryRequestBO);
        controlroom = new ControlRoomMenu(energyReadingDao, maintenanceRequestDao, energyBO, maintenanceBO);
        notification = new NotificationMenu(new NotificationDaoImpl(connections), userDao);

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
        addOptionsOf(session, menu);
        menu.show();
        System.out.println("Logged out.");
    }

    /**
     * What each role can open, the same as the menu of the HTML/JS demo (navigation.js).
     * Every role also has Notifications (the bell of the demo).
     * Analytics and the dashboards of the demo are not built yet.
     */
    private void addOptionsOf(Session session, Menu menu) {
        switch (session.role()) {
            case SUPER_ADMIN -> menu
                    .add("User Management", auth::show)
                    .add("Task Templates", task::taskTemplateMenu)
                    .add("Template Skills", task::templateSkillMenu)
                    .add("Assignments", engine::assignmentMenu)
                    .add("Assignment Mode", () -> engine.engineSettingMenu(session));
            case STAFF_MANAGER -> menu
                    .add("Employee Management", staff::employeeMenu)
                    .add("Employee Skills", staff::employeeSkillMenu)
                    .add("Shift Schedule", staff::shiftMenu)
                    .add("Attendance", staff::attendanceMenu)
                    .add("Assignments", engine::assignmentMenu)
                    .add("Assignment Mode", () -> engine.engineSettingMenu(session))
                    .add("Emergency override of a task", () -> task.overrideMenu(session));
            case RECEPTIONIST -> menu
                    .add("Guests", frontdesk::guestMenu)
                    .add("Check-In / Check-Out", () -> frontdesk.bookingMenu(session))
                    .add("Service Requests", () -> frontdesk.serviceRequestMenu(session))
                    .add("Room Status", frontdesk::roomMenu);
            case FLOOR_SUPERVISOR -> menu
                    .add("Tasks", () -> task.taskMenu(session))
                    .add("Escalations", () -> task.escalationMenu(session))
                    .add("Staff", staff::employeeMenu)
                    .add("Room Inspection", () -> frontdesk.inspectionMenu(session))
                    .add("Floor Stock", inventory::floorStockMenu)
                    .add("Inventory Requests", () -> inventory.internalRequestMenu(session));
            case INVENTORY_MANAGER -> menu
                    .add("Inventory Overview (items, low stock)", inventory::itemMenu)
                    .add("Floor Stock", inventory::floorStockMenu)
                    .add("Requests from floors", () -> inventory.internalRequestMenu(session))
                    .add("Vendors", inventory::vendorMenu)
                    .add("Vendor Orders", inventory::vendorOrderMenu);
            case CONTROL_ROOM -> menu
                    .add("Energy Monitoring", () -> controlroom.energyReadingMenu(session))
                    .add("Maintenance", () -> controlroom.maintenanceRequestMenu(session));
        }
        menu.add("Notifications", () -> notification.notificationMenu(session));
    }
}
