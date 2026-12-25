package com.optiserve.controlroom.bo.impl;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.controlroom.bo.EnergyBO;
import com.optiserve.controlroom.bo.MaintenanceBO;
import com.optiserve.controlroom.dao.EnergyReadingDao;
import com.optiserve.controlroom.entity.EnergyReading;
import com.optiserve.controlroom.entity.MaintenanceRequest;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.support.NoTransaction;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnergyBOImplTest {

    private final EnergyReadingDao energyReadingDao = mock(EnergyReadingDao.class);
    private final RoomDao roomDao = mock(RoomDao.class);
    private final TaskTemplateDao taskTemplateDao = mock(TaskTemplateDao.class);
    private final MaintenanceBO maintenanceBO = mock(MaintenanceBO.class);
    private final EnergyBOImpl energyBO =
            new EnergyBOImpl(new NoTransaction(), energyReadingDao, roomDao, taskTemplateDao, maintenanceBO);

    private EnergyReading reading(String consumption, String threshold) {
        EnergyReading reading = new EnergyReading();
        reading.setReadingId(5L);
        reading.setRoomNo(101);
        reading.setReadingDate(LocalDate.now());
        reading.setConsumptionKwh(new BigDecimal(consumption));
        reading.setThresholdKwh(new BigDecimal(threshold));
        when(roomDao.findById(101)).thenReturn(Optional.of(new Room()));
        when(energyReadingDao.insert(reading)).thenReturn(reading);
        return reading;
    }

    private void repairTemplateExists() {
        TaskTemplate template = new TaskTemplate();
        template.setTemplateId(10L);
        template.setName("Electrical Repair");
        when(taskTemplateDao.findByCategory(TemplateCategory.MAINTENANCE)).thenReturn(List.of(template));
    }

    @Test
    void aReadingWithinTheLimitRaisesNothing() {
        repairTemplateExists();
        EnergyReading reading = reading("8.00", "10.00");

        EnergyBO.Result result = energyBO.record(reading, 9L);

        assertNull(result.maintenanceRequest());
        assertEquals(9L, reading.getRecordedBy());
        verify(maintenanceBO, never()).raise(any(), any(), any(), any(), any(), any());
    }

    @Test
    void aReadingAboveTheLimitRaisesAMediumMaintenanceRequest() {
        repairTemplateExists();
        EnergyReading reading = reading("12.00", "10.00");
        MaintenanceRequest request = new MaintenanceRequest();
        when(maintenanceBO.raise(eq(101), eq(10L), eq(Priority.MEDIUM), any(), eq(5L), eq(9L))).thenReturn(request);

        EnergyBO.Result result = energyBO.record(reading, 9L);

        assertSame(request, result.maintenanceRequest());
    }

    @Test
    void aReadingFarAboveTheLimitIsHighPriority() {
        repairTemplateExists();
        EnergyReading reading = reading("15.00", "10.00");
        MaintenanceRequest request = new MaintenanceRequest();
        when(maintenanceBO.raise(eq(101), eq(10L), eq(Priority.HIGH), any(), eq(5L), eq(9L))).thenReturn(request);

        assertSame(request, energyBO.record(reading, 9L).maintenanceRequest());
    }

    @Test
    void invalidReadingsAreRefused() {
        repairTemplateExists();

        EnergyReading negative = reading("-1", "10");
        assertThrows(BusinessRuleException.class, () -> energyBO.record(negative, 9L));

        EnergyReading noLimit = reading("5", "0");
        assertThrows(BusinessRuleException.class, () -> energyBO.record(noLimit, 9L));

        EnergyReading future = reading("5", "10");
        future.setReadingDate(LocalDate.now().plusDays(1));
        assertThrows(BusinessRuleException.class, () -> energyBO.record(future, 9L));

        verify(energyReadingDao, never()).insert(any());
    }

    @Test
    void oneReadingPerRoomPerDay() {
        repairTemplateExists();
        EnergyReading reading = reading("5", "10");
        EnergyReading earlier = new EnergyReading();
        earlier.setReadingDate(LocalDate.now());
        when(energyReadingDao.findByRoom(101)).thenReturn(List.of(earlier));

        assertThrows(BusinessRuleException.class, () -> energyBO.record(reading, 9L));
        verify(energyReadingDao, never()).insert(any());
    }

    @Test
    void anUnknownRoomIsRefused() {
        repairTemplateExists();
        EnergyReading reading = reading("5", "10");
        when(roomDao.findById(101)).thenReturn(Optional.empty());

        assertThrows(BusinessRuleException.class, () -> energyBO.record(reading, 9L));
    }
}
