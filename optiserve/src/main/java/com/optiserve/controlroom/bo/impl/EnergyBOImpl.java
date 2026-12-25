package com.optiserve.controlroom.bo.impl;

import com.optiserve.common.db.Transaction;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.controlroom.bo.EnergyBO;
import com.optiserve.controlroom.bo.MaintenanceBO;
import com.optiserve.controlroom.dao.EnergyReadingDao;
import com.optiserve.controlroom.entity.EnergyReading;
import com.optiserve.controlroom.entity.MaintenanceRequest;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A room that uses more energy than its limit probably has a fault, so a repair is requested automatically. */
public class EnergyBOImpl implements EnergyBO {

    private static final String REPAIR_TEMPLATE = "Electrical Repair";
    /** From 150% of the limit the repair is HIGH priority, below that MEDIUM. */
    private static final BigDecimal HIGH_PRIORITY_FACTOR = new BigDecimal("1.5");

    private final Transaction transaction;
    private final EnergyReadingDao energyReadingDao;
    private final RoomDao roomDao;
    private final TaskTemplateDao taskTemplateDao;
    private final MaintenanceBO maintenanceBO;

    public EnergyBOImpl(Transaction transaction, EnergyReadingDao energyReadingDao, RoomDao roomDao,
                        TaskTemplateDao taskTemplateDao, MaintenanceBO maintenanceBO) {
        this.transaction = transaction;
        this.energyReadingDao = energyReadingDao;
        this.roomDao = roomDao;
        this.taskTemplateDao = taskTemplateDao;
        this.maintenanceBO = maintenanceBO;
    }

    public Result record(EnergyReading reading, Long userId) {
        checkReading(reading);
        TaskTemplate repair = findRepairTemplate();

        return transaction.call(() -> {
            reading.setRecordedBy(userId);
            EnergyReading saved = energyReadingDao.insert(reading);

            boolean overLimit = saved.getConsumptionKwh().compareTo(saved.getThresholdKwh()) > 0;
            if (!overLimit) {
                return new Result(saved, null);
            }

            MaintenanceRequest request = maintenanceBO.raise(saved.getRoomNo(), repair.getTemplateId(),
                    priorityFor(saved), descriptionFor(saved), saved.getReadingId(), userId);
            return new Result(saved, request);
        });
    }

    private void checkReading(EnergyReading reading) {
        if (roomDao.findById(reading.getRoomNo()).isEmpty()) {
            throw new BusinessRuleException("Room " + reading.getRoomNo() + " does not exist");
        }
        if (reading.getConsumptionKwh().signum() < 0) {
            throw new BusinessRuleException("Consumption cannot be negative");
        }
        if (reading.getThresholdKwh().signum() <= 0) {
            throw new BusinessRuleException("The limit (threshold) must be greater than zero");
        }
        if (reading.getReadingDate().isAfter(LocalDate.now())) {
            throw new BusinessRuleException("The reading date cannot be in the future");
        }
        for (EnergyReading existing : energyReadingDao.findByRoom(reading.getRoomNo())) {
            if (existing.getReadingDate().equals(reading.getReadingDate())) {
                throw new BusinessRuleException("Room " + reading.getRoomNo() + " already has a reading for " + reading.getReadingDate());
            }
        }
    }

    private Priority priorityFor(EnergyReading reading) {
        BigDecimal highLimit = reading.getThresholdKwh().multiply(HIGH_PRIORITY_FACTOR);
        return reading.getConsumptionKwh().compareTo(highLimit) >= 0 ? Priority.HIGH : Priority.MEDIUM;
    }

    private String descriptionFor(EnergyReading reading) {
        return "Energy use " + reading.getConsumptionKwh() + " kWh is above the limit of " + reading.getThresholdKwh()
                + " kWh in room " + reading.getRoomNo() + " on " + reading.getReadingDate();
    }

    private TaskTemplate findRepairTemplate() {
        for (TaskTemplate template : taskTemplateDao.findByCategory(TemplateCategory.MAINTENANCE)) {
            if (REPAIR_TEMPLATE.equals(template.getName())) {
                return template;
            }
        }
        throw new BusinessRuleException("The task template '" + REPAIR_TEMPLATE + "' is missing");
    }
}
