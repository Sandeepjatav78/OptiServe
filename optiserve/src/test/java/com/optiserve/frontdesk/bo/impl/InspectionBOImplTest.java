package com.optiserve.frontdesk.bo.impl;

import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.frontdesk.dao.InspectionDao;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Inspection;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.support.NoTransaction;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InspectionBOImplTest {

    private final InspectionDao inspectionDao = mock(InspectionDao.class);
    private final RoomDao roomDao = mock(RoomDao.class);
    private final InspectionBOImpl inspectionBO = new InspectionBOImpl(new NoTransaction(), inspectionDao, roomDao);

    private Inspection inspectionOfRoom101(boolean maintenanceIssue, RoomStatus roomStatus) {
        Room room = new Room();
        room.setRoomNo(101);
        room.setStatus(roomStatus);
        when(roomDao.findById(101)).thenReturn(Optional.of(room));
        Inspection inspection = new Inspection();
        inspection.setRoomNo(101);
        inspection.setMaintenanceIssue(maintenanceIssue);
        when(inspectionDao.insert(inspection)).thenReturn(inspection);
        return inspection;
    }

    @Test
    void aGoodInspectionMakesTheRoomAvailable() {
        Inspection inspection = inspectionOfRoom101(false, RoomStatus.INSPECTION_PENDING);

        inspectionBO.record(inspection, 9L);

        assertEquals(9L, inspection.getInspectedBy());
        verify(roomDao).updateStatus(101, RoomStatus.AVAILABLE);
    }

    @Test
    void aMaintenanceIssueSendsTheRoomToMaintenance() {
        Inspection inspection = inspectionOfRoom101(true, RoomStatus.INSPECTION_PENDING);

        inspectionBO.record(inspection, 9L);

        verify(roomDao).updateStatus(101, RoomStatus.MAINTENANCE);
    }

    @Test
    void anOccupiedRoomCannotBeInspected() {
        Inspection inspection = inspectionOfRoom101(false, RoomStatus.OCCUPIED);

        assertThrows(BusinessRuleException.class, () -> inspectionBO.record(inspection, 9L));
        verify(inspectionDao, never()).insert(any());
    }
}
