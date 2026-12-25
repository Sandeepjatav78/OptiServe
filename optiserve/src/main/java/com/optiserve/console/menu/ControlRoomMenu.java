package com.optiserve.console.menu;

import com.optiserve.auth.bo.Session;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.common.util.Validation;
import com.optiserve.controlroom.bo.EnergyBO;
import com.optiserve.controlroom.bo.MaintenanceBO;
import com.optiserve.controlroom.dao.EnergyReadingDao;
import com.optiserve.controlroom.dao.MaintenanceRequestDao;
import com.optiserve.controlroom.entity.EnergyReading;
import com.optiserve.controlroom.entity.MaintenanceRequest;

import java.util.List;

/** Console menu for the Control Room tables. */
public class ControlRoomMenu {

    private final EnergyReadingDao energyReadingDao;
    private final MaintenanceRequestDao maintenanceRequestDao;
    private final EnergyBO energyBO;
    private final MaintenanceBO maintenanceBO;

    public ControlRoomMenu(EnergyReadingDao energyReadingDao, MaintenanceRequestDao maintenanceRequestDao,
                           EnergyBO energyBO, MaintenanceBO maintenanceBO) {
        this.energyReadingDao = energyReadingDao;
        this.maintenanceRequestDao = maintenanceRequestDao;
        this.energyBO = energyBO;
        this.maintenanceBO = maintenanceBO;
    }

    public void energyReadingMenu(Session session) {
        new Menu("Energy Monitoring")
                .add("Record a reading", () -> recordReading(session))
                .add("Over threshold", () -> printEnergyReadings(energyReadingDao.findOverThreshold()))
                .add("List all", () -> printEnergyReadings(energyReadingDao.findAll()))
                .add("Find by date", () -> printEnergyReadings(energyReadingDao.findByDate(ConsoleInput.readDate("reading date", true, null))))
                .add("Find by room", () -> printEnergyReadings(energyReadingDao.findByRoom(ConsoleInput.readInt("room no", true, null))))
                .show();
    }

    private void recordReading(Session session) {
        EnergyBO.Result result = energyBO.record(readEnergyReading(new EnergyReading()), session.userId());

        System.out.println("Reading saved.");
        MaintenanceRequest request = result.maintenanceRequest();
        if (request == null) {
            System.out.println("The room is within its limit.");
        } else {
            System.out.println("Above the limit! Maintenance request " + request.getRequestCode() + " raised (task id " + request.getTaskId() + ").");
        }
    }

    private EnergyReading readEnergyReading(EnergyReading row) {
        row.setRoomNo(ConsoleInput.readInt("room no", true, row.getRoomNo()));
        row.setReadingDate(ConsoleInput.readDate("reading date", true, row.getReadingDate()));
        row.setConsumptionKwh(ConsoleInput.readDecimal("consumption kwh", true, row.getConsumptionKwh()));
        row.setThresholdKwh(ConsoleInput.readDecimal("threshold kwh", true, row.getThresholdKwh()));
        row.setRemarks(ConsoleInput.readString("remarks", false, row.getRemarks()));
        return row;
    }

    private void printEnergyReadings(List<EnergyReading> rows) {
        TablePrinter.print(
                new String[] {"reading_id", "room_no", "reading_date", "consumption_kwh", "threshold_kwh", "remarks", "recorded_by", "recorded_at"},
                rows,
                r -> new Object[] {r.getReadingId(), r.getRoomNo(), r.getReadingDate(), r.getConsumptionKwh(), r.getThresholdKwh(), r.getRemarks(), r.getRecordedBy(), r.getRecordedAt()});
    }

    public void maintenanceRequestMenu(Session session) {
        new Menu("Maintenance")
                .add("New maintenance request", () -> newMaintenanceRequest(session))
                .add("List all", () -> printMaintenanceRequests(maintenanceRequestDao.findAll()))
                .add("Find by request id", () -> MenuSupport.showOne(maintenanceRequestDao.findById(ConsoleInput.readLong("request id", true, null)), this::printMaintenanceRequests))
                .add("Find by room", () -> printMaintenanceRequests(maintenanceRequestDao.findByRoom(ConsoleInput.readInt("room no", true, null))))
                .show();
    }

    private void newMaintenanceRequest(Session session) {
        Integer roomNo = ConsoleInput.readInt("room no", true, null);
        Long templateId = ConsoleInput.readLong("repair type (task template id)", true, null);
        Priority priority = ConsoleInput.readEnum("priority (empty = default of the type)", false, null, Priority.class);
        String description = ConsoleInput.readString("description", true, null, Validation::description);

        MaintenanceRequest request = maintenanceBO.raise(roomNo, templateId, priority, description, null, session.userId());

        System.out.println("Request " + request.getRequestCode() + " saved and linked to task id " + request.getTaskId() + ".");
    }

    private void printMaintenanceRequests(List<MaintenanceRequest> rows) {
        TablePrinter.print(
                new String[] {"request_id", "request_code", "room_no", "template_id", "priority", "description", "reading_id", "inspection_id", "task_id", "raised_by", "raised_at"},
                rows,
                r -> new Object[] {r.getRequestId(), r.getRequestCode(), r.getRoomNo(), r.getTemplateId(), r.getPriority(), r.getDescription(), r.getReadingId(), r.getInspectionId(), r.getTaskId(), r.getRaisedBy(), r.getRaisedAt()});
    }
}
