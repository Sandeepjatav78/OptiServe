package com.optiserve.frontdesk.bo.impl;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.frontdesk.dao.BookingDao;
import com.optiserve.frontdesk.dao.GuestDao;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Booking;
import com.optiserve.frontdesk.entity.Guest;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingBOImplTest {

    private final BookingDao bookingDao = mock(BookingDao.class);
    private final GuestDao guestDao = mock(GuestDao.class);
    private final RoomDao roomDao = mock(RoomDao.class);
    private final TaskTemplateDao taskTemplateDao = mock(TaskTemplateDao.class);
    private final TaskBO taskBO = mock(TaskBO.class);
    private final BookingBOImpl bookingBO =
            new BookingBOImpl(new NoTransaction(), bookingDao, guestDao, roomDao, taskTemplateDao, taskBO);

    private void roomIs(RoomStatus status) {
        Room room = new Room();
        room.setRoomNo(101);
        room.setStatus(status);
        when(roomDao.findById(101)).thenReturn(Optional.of(room));
    }

    private Booking openBooking() {
        Booking booking = new Booking();
        booking.setBookingId(7L);
        booking.setBookingCode("BK1007");
        booking.setRoomNo(101);
        when(bookingDao.findById(7L)).thenReturn(Optional.of(booking));
        return booking;
    }

    @Test
    void checkInSavesTheBookingAndMakesTheRoomOccupied() {
        when(guestDao.findById(3L)).thenReturn(Optional.of(new Guest()));
        roomIs(RoomStatus.AVAILABLE);
        Booking saved = new Booking();
        when(bookingDao.insert(any())).thenReturn(saved);

        Booking result = bookingBO.checkIn(3L, 101, (short) 2, 9L);

        assertSame(saved, result);
        verify(roomDao).updateStatus(101, RoomStatus.OCCUPIED);
    }

    @Test
    void checkInRefusesARoomThatIsNotAvailable() {
        when(guestDao.findById(3L)).thenReturn(Optional.of(new Guest()));
        roomIs(RoomStatus.OCCUPIED);

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> bookingBO.checkIn(3L, 101, (short) 2, 9L));

        assertEquals("Room 101 is not available (it is OCCUPIED)", e.getMessage());
        verify(bookingDao, never()).insert(any());
    }

    @Test
    void checkInRefusesAnUnknownGuest() {
        when(guestDao.findById(3L)).thenReturn(Optional.empty());

        assertThrows(BusinessRuleException.class, () -> bookingBO.checkIn(3L, 101, (short) 2, 9L));
        verify(bookingDao, never()).insert(any());
    }

    @Test
    void checkInRefusesWrongNumberOfNights() {
        assertThrows(BusinessRuleException.class, () -> bookingBO.checkIn(3L, 101, (short) 0, 9L));
        assertThrows(BusinessRuleException.class, () -> bookingBO.checkIn(3L, 101, (short) 31, 9L));
        assertThrows(BusinessRuleException.class, () -> bookingBO.checkIn(3L, 101, null, 9L));
    }

    @Test
    void checkOutClosesTheBookingCleansTheRoomAndCreatesTheTask() {
        openBooking();
        TaskTemplate cleaning = new TaskTemplate();
        cleaning.setTemplateId(1L);
        cleaning.setName("Room Cleaning");
        when(taskTemplateDao.findByCategory(TemplateCategory.HOUSEKEEPING)).thenReturn(List.of(cleaning));
        Task task = new Task();
        when(taskBO.createTask(eq(1L), eq(TaskSource.CHECK_OUT), eq("BK1007"), eq(101), any(), any(), eq(9L))).thenReturn(task);

        Task result = bookingBO.checkOut(7L, true, true, true, 9L);

        assertSame(task, result);
        verify(bookingDao).checkOut(eq(7L), eq(LocalDate.now()), eq(true), eq(true), eq(true), eq(9L));
        verify(roomDao).updateStatus(101, RoomStatus.CLEANING);
    }

    @Test
    void checkOutNeedsPaymentKeysAndVacatedRoom() {
        openBooking();

        assertThrows(BusinessRuleException.class, () -> bookingBO.checkOut(7L, false, true, true, 9L));
        assertThrows(BusinessRuleException.class, () -> bookingBO.checkOut(7L, true, false, true, 9L));
        assertThrows(BusinessRuleException.class, () -> bookingBO.checkOut(7L, true, true, false, 9L));
        verify(bookingDao, never()).checkOut(anyLong(), any(), anyBoolean(), anyBoolean(), anyBoolean(), any());
    }

    @Test
    void checkOutRefusesABookingThatIsAlreadyClosed() {
        openBooking().setCheckoutDate(LocalDate.now());

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> bookingBO.checkOut(7L, true, true, true, 9L));

        assertEquals("Booking BK1007 is already checked out", e.getMessage());
        verify(roomDao, never()).updateStatus(any(), any());
    }

    @Test
    void checkOutNeedsTheCleaningTemplate() {
        openBooking();
        when(taskTemplateDao.findByCategory(TemplateCategory.HOUSEKEEPING)).thenReturn(List.of());

        assertThrows(BusinessRuleException.class, () -> bookingBO.checkOut(7L, true, true, true, 9L));
        verify(bookingDao, never()).checkOut(anyLong(), any(), anyBoolean(), anyBoolean(), anyBoolean(), any());
        verify(taskBO, never()).createTask(any(), any(), any(), any(), any(), any(Priority.class), any());
    }
}
