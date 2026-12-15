package com.optiserve.console.menu;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.common.util.Validation;
import com.optiserve.controlroom.dao.EnergyReadingDao;
import com.optiserve.controlroom.dao.MaintenanceRequestDao;
import com.optiserve.controlroom.entity.EnergyReading;
import com.optiserve.controlroom.entity.MaintenanceRequest;

import java.util.List;

/** Console menu for the Control Room tables. */
public class ControlRoomMenu {

    private final EnergyReadingDao energyReadingDao;
    private final MaintenanceRequestDao maintenanceRequestDao;

    public ControlRoomMenu(EnergyReadingDao energyReadingDao, MaintenanceRequestDao maintenanceRequestDao) {
        this.energyReadingDao = energyReadingDao;
        this.maintenanceRequestDao = maintenanceRequestDao;
    }

    public void show() {
        new Menu("Control Room")
                .add("Energy Readings", this::energyReadingMenu)
                .add("Maintenance Requests", this::maintenanceRequestMenu)
                .show();
    }

    public void energyReadingMenu() {
        CrudMenu.create("Energy Readings", energyReadingDao, this::printEnergyReadings,
                        () -> ConsoleInput.readLong("reading id", true, null),
                        EnergyReading::new, this::readEnergyReading)
                .add("Find by date", () -> printEnergyReadings(energyReadingDao.findByDate(ConsoleInput.readDate("reading date", true, null))))
                .add("Find by room", () -> printEnergyReadings(energyReadingDao.findByRoom(ConsoleInput.readInt("room no", true, null))))
                .add("Over threshold", () -> printEnergyReadings(energyReadingDao.findOverThreshold()))
                .show();
    }

    private EnergyReading readEnergyReading(EnergyReading row) {
        row.setRoomNo(ConsoleInput.readInt("room no", true, row.getRoomNo()));
        row.setReadingDate(ConsoleInput.readDate("reading date", true, row.getReadingDate()));
        row.setConsumptionKwh(ConsoleInput.readDecimal("consumption kwh", true, row.getConsumptionKwh()));
        row.setThresholdKwh(ConsoleInput.readDecimal("threshold kwh", true, row.getThresholdKwh()));
        row.setRemarks(ConsoleInput.readString("remarks", false, row.getRemarks()));
        row.setRecordedBy(ConsoleInput.readLong("recorded by", false, row.getRecordedBy()));
        return row;
    }

    private void printEnergyReadings(List<EnergyReading> rows) {
        TablePrinter.print(
                new String[] {"reading_id", "room_no", "reading_date", "consumption_kwh", "threshold_kwh", "remarks", "recorded_by", "recorded_at"},
                rows,
                r -> new Object[] {r.getReadingId(), r.getRoomNo(), r.getReadingDate(), r.getConsumptionKwh(), r.getThresholdKwh(), r.getRemarks(), r.getRecordedBy(), r.getRecordedAt()});
    }

    public void maintenanceRequestMenu() {
        CrudMenu.create("Maintenance Requests", maintenanceRequestDao, this::printMaintenanceRequests,
                        () -> ConsoleInput.readLong("request id", true, null),
                        MaintenanceRequest::new, this::readMaintenanceRequest)
                .add("Find by room", () -> printMaintenanceRequests(maintenanceRequestDao.findByRoom(ConsoleInput.readInt("room no", true, null))))
                .add("Link task", () -> MenuSupport.showChanged(maintenanceRequestDao.linkTask(ConsoleInput.readLong("request id", true, null), ConsoleInput.readLong("task id", true, null))))
                .show();
    }

    private MaintenanceRequest readMaintenanceRequest(MaintenanceRequest row) {
        row.setRoomNo(ConsoleInput.readInt("room no", true, row.getRoomNo()));
        row.setTemplateId(ConsoleInput.readLong("template id", true, row.getTemplateId()));
        row.setPriority(ConsoleInput.readEnum("priority", true, row.getPriority(), Priority.class));
        row.setDescription(ConsoleInput.readString("description", true, row.getDescription(), Validation::description));
        row.setReadingId(ConsoleInput.readLong("reading id", false, row.getReadingId()));
        row.setInspectionId(ConsoleInput.readLong("inspection id", false, row.getInspectionId()));
        row.setTaskId(ConsoleInput.readLong("task id", false, row.getTaskId()));
        row.setRaisedBy(ConsoleInput.readLong("raised by", false, row.getRaisedBy()));
        return row;
    }

    private void printMaintenanceRequests(List<MaintenanceRequest> rows) {
        TablePrinter.print(
                new String[] {"request_id", "request_code", "room_no", "template_id", "priority", "description", "reading_id", "inspection_id", "task_id", "raised_by", "raised_at"},
                rows,
                r -> new Object[] {r.getRequestId(), r.getRequestCode(), r.getRoomNo(), r.getTemplateId(), r.getPriority(), r.getDescription(), r.getReadingId(), r.getInspectionId(), r.getTaskId(), r.getRaisedBy(), r.getRaisedAt()});
    }
}
