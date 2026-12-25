package com.optiserve.frontdesk.bo.impl;

import com.optiserve.common.db.Transaction;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.common.util.Validation;
import com.optiserve.frontdesk.bo.ServiceRequestBO;
import com.optiserve.frontdesk.dao.BookingDao;
import com.optiserve.frontdesk.dao.ServiceRequestDao;
import com.optiserve.frontdesk.entity.Booking;
import com.optiserve.frontdesk.entity.ServiceRequest;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

/** A service request always gets its own task, so nothing the guest asks for is forgotten. */
public class ServiceRequestBOImpl implements ServiceRequestBO {

    private final Transaction transaction;
    private final ServiceRequestDao serviceRequestDao;
    private final BookingDao bookingDao;
    private final TaskTemplateDao taskTemplateDao;
    private final TaskBO taskBO;

    public ServiceRequestBOImpl(Transaction transaction, ServiceRequestDao serviceRequestDao, BookingDao bookingDao,
                                TaskTemplateDao taskTemplateDao, TaskBO taskBO) {
        this.transaction = transaction;
        this.serviceRequestDao = serviceRequestDao;
        this.bookingDao = bookingDao;
        this.taskTemplateDao = taskTemplateDao;
        this.taskBO = taskBO;
    }

    public ServiceRequest create(Long bookingId, Long templateId, Priority priority, String description, Long userId) {
        String problem = Validation.description(description);
        if (!problem.isEmpty()) {
            throw new BusinessRuleException(problem);
        }
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking " + bookingId + " does not exist"));
        if (booking.getCheckoutDate() != null) {
            throw new BusinessRuleException("Booking " + booking.getBookingCode() + " is already checked out");
        }
        TaskTemplate template = taskTemplateDao.findById(templateId)
                .orElseThrow(() -> new BusinessRuleException("Request type " + templateId + " does not exist"));
        if (template.getCategory() != TemplateCategory.GUEST_SERVICE && template.getCategory() != TemplateCategory.HOUSEKEEPING) {
            throw new BusinessRuleException("'" + template.getName() + "' is not a guest service. Choose a guest service or housekeeping type");
        }
        Priority finalPriority = priority != null ? priority : template.getDefaultPriority();

        return transaction.call(() -> {
            ServiceRequest request = new ServiceRequest();
            request.setBookingId(bookingId);
            request.setTemplateId(templateId);
            request.setPriority(finalPriority);
            request.setDescription(description);
            request.setCreatedBy(userId);
            ServiceRequest saved = serviceRequestDao.insert(request);

            Task task = taskBO.createTask(templateId, TaskSource.SERVICE_REQUEST, saved.getRequestCode(),
                    booking.getRoomNo(), description, finalPriority, userId);
            serviceRequestDao.linkTask(saved.getRequestId(), task.getTaskId());

            return serviceRequestDao.findById(saved.getRequestId()).orElse(saved);
        });
    }
}
