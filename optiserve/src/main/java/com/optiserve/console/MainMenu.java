package com.optiserve.console;

import com.optiserve.auth.dao.impl.UserDaoImpl;
import com.optiserve.auth.dao.impl.UserFloorDaoImpl;
import com.optiserve.common.db.JdbcHelper;
import com.optiserve.console.menu.AuthMenu;
import com.optiserve.console.menu.ControlRoomMenu;
import com.optiserve.console.menu.EngineMenu;
import com.optiserve.console.menu.FrontDeskMenu;
import com.optiserve.console.menu.InventoryMenu;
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

/** The first menu. All DAO objects are created here and passed to the menus. */
public class MainMenu {

    private final JdbcHelper jdbc;

    public MainMenu(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public void show() {
        AuthMenu auth = new AuthMenu(
                new UserDaoImpl(jdbc),
                new UserFloorDaoImpl(jdbc));
        StaffMenu staff = new StaffMenu(
                new ShiftDaoImpl(jdbc),
                new SkillDaoImpl(jdbc),
                new EmployeeDaoImpl(jdbc),
                new EmployeeSkillDaoImpl(jdbc),
                new AttendanceDaoImpl(jdbc));
        TaskMenu task = new TaskMenu(
                new TaskTemplateDaoImpl(jdbc),
                new TemplateSkillDaoImpl(jdbc),
                new TaskDaoImpl(jdbc),
                new TaskHistoryDaoImpl(jdbc),
                new EscalationDaoImpl(jdbc));
        EngineMenu engine = new EngineMenu(
                new ModeWeightDaoImpl(jdbc),
                new EngineSettingDaoImpl(jdbc),
                new AssignmentDaoImpl(jdbc),
                new AssignmentScoreDaoImpl(jdbc));
        FrontDeskMenu frontdesk = new FrontDeskMenu(
                new RoomDaoImpl(jdbc),
                new GuestDaoImpl(jdbc),
                new BookingDaoImpl(jdbc),
                new ServiceRequestDaoImpl(jdbc),
                new InspectionDaoImpl(jdbc));
        InventoryMenu inventory = new InventoryMenu(
                new VendorDaoImpl(jdbc),
                new ItemDaoImpl(jdbc),
                new FloorStockDaoImpl(jdbc),
                new InternalRequestDaoImpl(jdbc),
                new VendorOrderDaoImpl(jdbc));
        ControlRoomMenu controlroom = new ControlRoomMenu(
                new EnergyReadingDaoImpl(jdbc),
                new MaintenanceRequestDaoImpl(jdbc));
        NotificationMenu notification = new NotificationMenu(
                new NotificationDaoImpl(jdbc));
        DbSummary summary = new DbSummary(jdbc);

        new Menu("OptiServe - main menu")
                .add("Auth", auth::show)
                .add("Staff", staff::show)
                .add("Task", task::show)
                .add("Engine", engine::show)
                .add("Front Desk", frontdesk::show)
                .add("Inventory", inventory::show)
                .add("Control Room", controlroom::show)
                .add("Notification", notification::show)
                .add("DB summary", summary::show)
                .show();
    }
}
