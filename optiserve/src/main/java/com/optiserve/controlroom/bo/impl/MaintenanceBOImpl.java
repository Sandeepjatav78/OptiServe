package com.optiserve.controlroom.bo.impl;

import com.optiserve.common.db.Transaction;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.common.util.Validation;
import com.optiserve.controlroom.bo.MaintenanceBO;
import com.optiserve.controlroom.dao.MaintenanceRequestDao;
import com.optiserve.controlroom.entity.MaintenanceRequest;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

/** Every maintenance request gets a repair task, so no request is forgotten. */
public class MaintenanceBOImpl implements MaintenanceBO {

    private final Transaction transaction;
    private final MaintenanceRequestDao maintenanceRequestDao;
    private final RoomDao roomDao;
    private final TaskTemplateDao taskTemplateDao;
    private final TaskBO taskBO;

    public MaintenanceBOImpl(Transaction transaction, MaintenanceRequestDao maintenanceRequestDao, RoomDao roomDao,
                             TaskTemplateDao taskTemplateDao, TaskBO taskBO) {
        this.transaction = transaction;
        this.maintenanceRequestDao = maintenanceRequestDao;
        this.roomDao = roomDao;
        this.taskTemplateDao = taskTemplateDao;
        this.taskBO = taskBO;
    }

    public MaintenanceRequest raise(Integer roomNo, Long templateId, Priority priority, String description, Long readingId, Long userId) {
        String problem = Validation.description(description);
        if (!problem.isEmpty()) {
            throw new BusinessRuleException(problem);
        }
        Room room = roomDao.findById(roomNo)
                .orElseThrow(() -> new BusinessRuleException("Room " + roomNo + " does not exist"));
        TaskTemplate template = taskTemplateDao.findById(templateId)
                .orElseThrow(() -> new BusinessRuleException("Repair type " + templateId + " does not exist"));
        if (template.getCategory() != TemplateCategory.MAINTENANCE) {
            throw new BusinessRuleException("'" + template.getName() + "' is not a repair type. Choose a maintenance template");
        }
        Priority finalPriority = priority != null ? priority : template.getDefaultPriority();

        return transaction.call(() -> {
            MaintenanceRequest request = new MaintenanceRequest();
            request.setRoomNo(roomNo);
            request.setTemplateId(templateId);
            request.setPriority(finalPriority);
            request.setDescription(description);
            request.setReadingId(readingId);
            request.setRaisedBy(userId);
            MaintenanceRequest saved = maintenanceRequestDao.insert(request);

            if (room.getStatus() == RoomStatus.AVAILABLE) {
                roomDao.updateStatus(roomNo, RoomStatus.MAINTENANCE);
            }

            Task task = taskBO.createTask(templateId, TaskSource.MAINTENANCE, saved.getRequestCode(),
                    roomNo, description, finalPriority, userId);
            maintenanceRequestDao.linkTask(saved.getRequestId(), task.getTaskId());

            return maintenanceRequestDao.findById(saved.getRequestId()).orElse(saved);
        });
    }
}
