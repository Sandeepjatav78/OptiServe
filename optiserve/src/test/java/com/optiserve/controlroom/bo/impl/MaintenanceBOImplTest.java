package com.optiserve.controlroom.bo.impl;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.controlroom.dao.MaintenanceRequestDao;
import com.optiserve.controlroom.entity.MaintenanceRequest;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.support.NoTransaction;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MaintenanceBOImplTest {

    private final MaintenanceRequestDao maintenanceRequestDao = mock(MaintenanceRequestDao.class);
    private final RoomDao roomDao = mock(RoomDao.class);
    private final TaskTemplateDao taskTemplateDao = mock(TaskTemplateDao.class);
    private final TaskBO taskBO = mock(TaskBO.class);
    private final MaintenanceBOImpl maintenanceBO =
            new MaintenanceBOImpl(new NoTransaction(), maintenanceRequestDao, roomDao, taskTemplateDao, taskBO);

    private void roomIs(RoomStatus status) {
        Room room = new Room();
        room.setRoomNo(101);
        room.setStatus(status);
        when(roomDao.findById(101)).thenReturn(Optional.of(room));
    }

    private void template(TemplateCategory category) {
        TaskTemplate template = new TaskTemplate();
        template.setTemplateId(10L);
        template.setName("Electrical Repair");
        template.setCategory(category);
        template.setDefaultPriority(Priority.HIGH);
        when(taskTemplateDao.findById(10L)).thenReturn(Optional.of(template));
    }

    private MaintenanceRequest savedRequest() {
        MaintenanceRequest saved = new MaintenanceRequest();
        saved.setRequestId(30L);
        saved.setRequestCode("MR-1030");
        when(maintenanceRequestDao.insert(any())).thenReturn(saved);
        when(maintenanceRequestDao.findById(30L)).thenReturn(Optional.of(saved));
        return saved;
    }

    private void taskCreated() {
        Task task = new Task();
        task.setTaskId(90L);
        when(taskBO.createTask(eq(10L), eq(TaskSource.MAINTENANCE), eq("MR-1030"), eq(101), any(), eq(Priority.HIGH), eq(9L)))
                .thenReturn(task);
    }

    @Test
    void raiseSavesTheRequestMakesTheTaskAndLinksThem() {
        roomIs(RoomStatus.OCCUPIED);
        template(TemplateCategory.MAINTENANCE);
        savedRequest();
        taskCreated();

        MaintenanceRequest result = maintenanceBO.raise(101, 10L, null, "The AC makes a loud noise", 5L, 9L);

        assertEquals("MR-1030", result.getRequestCode());
        verify(maintenanceRequestDao).linkTask(30L, 90L);
        verify(roomDao, never()).updateStatus(any(), any());     // a guest is in the room: its status stays
    }

    @Test
    void anAvailableRoomIsTakenOutOfServiceWhileItIsRepaired() {
        roomIs(RoomStatus.AVAILABLE);
        template(TemplateCategory.MAINTENANCE);
        savedRequest();
        taskCreated();

        maintenanceBO.raise(101, 10L, null, "The AC makes a loud noise", null, 9L);

        verify(roomDao).updateStatus(101, RoomStatus.MAINTENANCE);
    }

    @Test
    void raiseRefusesAShortDescriptionAnUnknownRoomAndANonRepairTemplate() {
        assertThrows(BusinessRuleException.class, () -> maintenanceBO.raise(101, 10L, null, "AC", null, 9L));

        when(roomDao.findById(101)).thenReturn(Optional.empty());
        assertThrows(BusinessRuleException.class, () -> maintenanceBO.raise(101, 10L, null, "The AC makes a loud noise", null, 9L));

        roomIs(RoomStatus.AVAILABLE);
        template(TemplateCategory.GUEST_SERVICE);
        assertThrows(BusinessRuleException.class, () -> maintenanceBO.raise(101, 10L, null, "The AC makes a loud noise", null, 9L));

        verify(maintenanceRequestDao, never()).insert(any());
    }
}
