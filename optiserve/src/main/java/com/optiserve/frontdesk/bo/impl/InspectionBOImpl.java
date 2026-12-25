package com.optiserve.frontdesk.bo.impl;

import com.optiserve.common.db.Transaction;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.frontdesk.bo.InspectionBO;
import com.optiserve.frontdesk.dao.InspectionDao;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Inspection;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;

/** The inspection is the last step before a room can be given to a new guest. */
public class InspectionBOImpl implements InspectionBO {

    private final Transaction transaction;
    private final InspectionDao inspectionDao;
    private final RoomDao roomDao;

    public InspectionBOImpl(Transaction transaction, InspectionDao inspectionDao, RoomDao roomDao) {
        this.transaction = transaction;
        this.inspectionDao = inspectionDao;
        this.roomDao = roomDao;
    }

    public Inspection record(Inspection inspection, Long userId) {
        Integer roomNo = inspection.getRoomNo();
        Room room = roomDao.findById(roomNo)
                .orElseThrow(() -> new BusinessRuleException("Room " + roomNo + " does not exist"));
        if (room.getStatus() != RoomStatus.INSPECTION_PENDING && room.getStatus() != RoomStatus.CLEANING) {
            throw new BusinessRuleException("Room " + roomNo + " does not wait for an inspection (it is " + room.getStatus() + ")");
        }

        return transaction.call(() -> {
            inspection.setInspectedBy(userId);
            Inspection saved = inspectionDao.insert(inspection);

            boolean needsMaintenance = Boolean.TRUE.equals(inspection.getMaintenanceIssue());
            roomDao.updateStatus(roomNo, needsMaintenance ? RoomStatus.MAINTENANCE : RoomStatus.AVAILABLE);
            return saved;
        });
    }
}
