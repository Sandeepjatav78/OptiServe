package com.optiserve.frontdesk.bo.impl;

import com.optiserve.common.db.Transaction;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.frontdesk.bo.BookingBO;
import com.optiserve.frontdesk.dao.BookingDao;
import com.optiserve.frontdesk.dao.GuestDao;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Booking;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

import java.time.LocalDate;

/** Check-in: room Available -> Occupied. Check-out: room Occupied -> Cleaning, and a cleaning task is created. */
public class BookingBOImpl implements BookingBO {

    private static final int MAX_NIGHTS = 30;
    private static final String CLEANING_TEMPLATE = "Room Cleaning";

    private final Transaction transaction;
    private final BookingDao bookingDao;
    private final GuestDao guestDao;
    private final RoomDao roomDao;
    private final TaskTemplateDao taskTemplateDao;
    private final TaskBO taskBO;

    public BookingBOImpl(Transaction transaction, BookingDao bookingDao, GuestDao guestDao, RoomDao roomDao,
                         TaskTemplateDao taskTemplateDao, TaskBO taskBO) {
        this.transaction = transaction;
        this.bookingDao = bookingDao;
        this.guestDao = guestDao;
        this.roomDao = roomDao;
        this.taskTemplateDao = taskTemplateDao;
        this.taskBO = taskBO;
    }

    public Booking checkIn(Long guestId, Integer roomNo, Short nights, Long userId) {
        if (nights == null || nights < 1 || nights > MAX_NIGHTS) {
            throw new BusinessRuleException("Nights must be between 1 and " + MAX_NIGHTS);
        }
        if (guestDao.findById(guestId).isEmpty()) {
            throw new BusinessRuleException("Guest " + guestId + " does not exist. Add the guest first");
        }
        Room room = roomDao.findById(roomNo)
                .orElseThrow(() -> new BusinessRuleException("Room " + roomNo + " does not exist"));
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            throw new BusinessRuleException("Room " + roomNo + " is not available (it is " + room.getStatus() + ")");
        }

        return transaction.call(() -> {
            Booking booking = new Booking();
            booking.setGuestId(guestId);
            booking.setRoomNo(roomNo);
            booking.setCheckInDate(LocalDate.now());
            booking.setNights(nights);
            booking.setCheckedInBy(userId);
            Booking saved = bookingDao.insert(booking);

            roomDao.updateStatus(roomNo, RoomStatus.OCCUPIED);
            return saved;
        });
    }

    public Task checkOut(Long bookingId, boolean roomVacated, boolean paymentCompleted, boolean keysReturned, Long userId) {
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking " + bookingId + " does not exist"));
        if (booking.getCheckoutDate() != null) {
            throw new BusinessRuleException("Booking " + booking.getBookingCode() + " is already checked out");
        }
        if (!roomVacated) {
            throw new BusinessRuleException("The guest has not vacated the room yet");
        }
        if (!paymentCompleted) {
            throw new BusinessRuleException("The payment is not completed yet");
        }
        if (!keysReturned) {
            throw new BusinessRuleException("The keys are not returned yet");
        }
        TaskTemplate cleaning = findCleaningTemplate();

        return transaction.call(() -> {
            bookingDao.checkOut(bookingId, LocalDate.now(), true, true, true, userId);
            roomDao.updateStatus(booking.getRoomNo(), RoomStatus.CLEANING);

            return taskBO.createTask(cleaning.getTemplateId(), TaskSource.CHECK_OUT, booking.getBookingCode(),
                    booking.getRoomNo(), "Clean room " + booking.getRoomNo() + " after check-out", null, userId);
        });
    }

    private TaskTemplate findCleaningTemplate() {
        for (TaskTemplate template : taskTemplateDao.findByCategory(TemplateCategory.HOUSEKEEPING)) {
            if (CLEANING_TEMPLATE.equals(template.getName())) {
                return template;
            }
        }
        throw new BusinessRuleException("The task template '" + CLEANING_TEMPLATE + "' is missing");
    }
}
