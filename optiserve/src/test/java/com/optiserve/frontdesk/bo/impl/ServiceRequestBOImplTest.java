package com.optiserve.frontdesk.bo.impl;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.frontdesk.dao.BookingDao;
import com.optiserve.frontdesk.dao.ServiceRequestDao;
import com.optiserve.frontdesk.entity.Booking;
import com.optiserve.frontdesk.entity.ServiceRequest;
import com.optiserve.support.NoTransaction;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServiceRequestBOImplTest {

    private final ServiceRequestDao serviceRequestDao = mock(ServiceRequestDao.class);
    private final BookingDao bookingDao = mock(BookingDao.class);
    private final TaskTemplateDao taskTemplateDao = mock(TaskTemplateDao.class);
    private final TaskBO taskBO = mock(TaskBO.class);
    private final ServiceRequestBOImpl serviceRequestBO =
            new ServiceRequestBOImpl(new NoTransaction(), serviceRequestDao, bookingDao, taskTemplateDao, taskBO);

    private Booking booking() {
        Booking booking = new Booking();
        booking.setBookingId(7L);
        booking.setRoomNo(101);
        when(bookingDao.findById(7L)).thenReturn(Optional.of(booking));
        return booking;
    }

    private void template(TemplateCategory category) {
        TaskTemplate template = new TaskTemplate();
        template.setTemplateId(5L);
        template.setName("Amenity Delivery");
        template.setCategory(category);
        template.setDefaultPriority(Priority.MEDIUM);
        when(taskTemplateDao.findById(5L)).thenReturn(Optional.of(template));
    }

    @Test
    void createSavesTheRequestMakesTheTaskAndLinksThem() {
        booking();
        template(TemplateCategory.GUEST_SERVICE);
        ServiceRequest saved = new ServiceRequest();
        saved.setRequestId(40L);
        saved.setRequestCode("SR040");
        when(serviceRequestDao.insert(any())).thenReturn(saved);
        Task task = new Task();
        task.setTaskId(90L);
        when(taskBO.createTask(eq(5L), eq(TaskSource.SERVICE_REQUEST), eq("SR040"), eq(101), any(), eq(Priority.MEDIUM), eq(9L)))
                .thenReturn(task);
        when(serviceRequestDao.findById(40L)).thenReturn(Optional.of(saved));

        ServiceRequest result = serviceRequestBO.create(7L, 5L, null, "Two extra towels please", 9L);

        assertEquals("SR040", result.getRequestCode());
        verify(serviceRequestDao).linkTask(40L, 90L);
    }

    @Test
    void createRefusesAShortDescription() {
        assertThrows(BusinessRuleException.class, () -> serviceRequestBO.create(7L, 5L, null, "towels", 9L));
        verify(serviceRequestDao, never()).insert(any());
    }

    @Test
    void createRefusesABookingThatIsAlreadyCheckedOut() {
        booking().setCheckoutDate(LocalDate.now());
        template(TemplateCategory.GUEST_SERVICE);

        assertThrows(BusinessRuleException.class, () -> serviceRequestBO.create(7L, 5L, null, "Two extra towels please", 9L));
        verify(serviceRequestDao, never()).insert(any());
    }

    @Test
    void createRefusesAMaintenanceTemplate() {
        booking();
        template(TemplateCategory.MAINTENANCE);

        assertThrows(BusinessRuleException.class, () -> serviceRequestBO.create(7L, 5L, null, "Two extra towels please", 9L));
        verify(serviceRequestDao, never()).insert(any());
    }
}
