package com.optiserve.console.menu;

import com.optiserve.common.enums.Priority;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.common.util.Validation;
import com.optiserve.frontdesk.dao.BookingDao;
import com.optiserve.frontdesk.dao.GuestDao;
import com.optiserve.frontdesk.dao.InspectionDao;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.dao.ServiceRequestDao;
import com.optiserve.frontdesk.entity.Booking;
import com.optiserve.frontdesk.entity.Guest;
import com.optiserve.frontdesk.entity.Inspection;
import com.optiserve.frontdesk.entity.ProofType;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.frontdesk.entity.RoomType;
import com.optiserve.frontdesk.entity.ServiceRequest;

import java.util.List;

/** Console menu for the Front Desk tables. */
public class FrontDeskMenu {

    private final RoomDao roomDao;
    private final GuestDao guestDao;
    private final BookingDao bookingDao;
    private final ServiceRequestDao serviceRequestDao;
    private final InspectionDao inspectionDao;

    public FrontDeskMenu(RoomDao roomDao, GuestDao guestDao, BookingDao bookingDao, ServiceRequestDao serviceRequestDao, InspectionDao inspectionDao) {
        this.roomDao = roomDao;
        this.guestDao = guestDao;
        this.bookingDao = bookingDao;
        this.serviceRequestDao = serviceRequestDao;
        this.inspectionDao = inspectionDao;
    }

    public void show() {
        new Menu("Front Desk")
                .add("Rooms", this::roomMenu)
                .add("Guests", this::guestMenu)
                .add("Bookings", this::bookingMenu)
                .add("Service Requests", this::serviceRequestMenu)
                .add("Inspections", this::inspectionMenu)
                .show();
    }

    public void roomMenu() {
        CrudMenu.create("Rooms", roomDao, this::printRooms,
                        () -> ConsoleInput.readInt("room no", true, null),
                        Room::new, this::readRoom)
                .add("Find by floor", () -> printRooms(roomDao.findByFloor(ConsoleInput.readShort("floor no", true, null))))
                .add("Find by status", () -> printRooms(roomDao.findByStatus(ConsoleInput.readEnum("status", true, null, RoomStatus.class))))
                .add("Update status", () -> MenuSupport.showChanged(roomDao.updateStatus(ConsoleInput.readInt("room no", true, null), ConsoleInput.readEnum("status", true, null, RoomStatus.class))))
                .show();
    }

    private Room readRoom(Room row) {
        if (row.getRoomNo() == null) {
            row.setRoomNo(ConsoleInput.readInt("room no", true, row.getRoomNo()));
        }
        row.setFloorNo(ConsoleInput.readShort("floor no", true, row.getFloorNo()));
        row.setRoomType(ConsoleInput.readEnum("room type", true, row.getRoomType(), RoomType.class));
        row.setStatus(ConsoleInput.readEnum("status", false, row.getStatus(), RoomStatus.class));
        return row;
    }

    private void printRooms(List<Room> rows) {
        TablePrinter.print(
                new String[] {"room_no", "floor_no", "room_type", "status"},
                rows,
                r -> new Object[] {r.getRoomNo(), r.getFloorNo(), r.getRoomType(), r.getStatus()});
    }

    public void guestMenu() {
        CrudMenu.create("Guests", guestDao, this::printGuests,
                        () -> ConsoleInput.readLong("guest id", true, null),
                        Guest::new, this::readGuest)
                .add("Find by mobile", () -> MenuSupport.showOne(guestDao.findByMobile(ConsoleInput.readString("mobile", true, null)), this::printGuests))
                .show();
    }

    private Guest readGuest(Guest row) {
        row.setFullName(ConsoleInput.readString("full name", true, row.getFullName(), Validation::name));
        row.setMobile(ConsoleInput.readString("mobile", true, row.getMobile(), Validation::phone));
        row.setProofType(ConsoleInput.readEnum("proof type", true, row.getProofType(), ProofType.class));
        row.setIdNumber(ConsoleInput.readString("id number", true, row.getIdNumber(), Validation::idNumber));
        return row;
    }

    private void printGuests(List<Guest> rows) {
        TablePrinter.print(
                new String[] {"guest_id", "full_name", "mobile", "proof_type", "id_number"},
                rows,
                r -> new Object[] {r.getGuestId(), r.getFullName(), r.getMobile(), r.getProofType(), r.getIdNumber()});
    }

    public void bookingMenu() {
        CrudMenu.create("Bookings", bookingDao, this::printBookings,
                        () -> ConsoleInput.readLong("booking id", true, null),
                        Booking::new, this::readBooking)
                .add("Find by booking code", () -> MenuSupport.showOne(bookingDao.findByBookingCode(ConsoleInput.readString("booking code", true, null)), this::printBookings))
                .add("Open bookings", () -> printBookings(bookingDao.findOpen()))
                .add("Open booking of a room", () -> MenuSupport.showOne(bookingDao.findOpenByRoom(ConsoleInput.readInt("room no", true, null)), this::printBookings))
                .add("Check out", () -> MenuSupport.showChanged(bookingDao.checkOut(
                        ConsoleInput.readLong("booking id", true, null),
                        ConsoleInput.readDate("checkout date", true, null),
                        ConsoleInput.readBoolean("room vacated", true, null),
                        ConsoleInput.readBoolean("payment completed", true, null),
                        ConsoleInput.readBoolean("keys returned", true, null),
                        ConsoleInput.readLong("checked out by", false, null))))
                .show();
    }

    private Booking readBooking(Booking row) {
        row.setGuestId(ConsoleInput.readLong("guest id", true, row.getGuestId()));
        row.setRoomNo(ConsoleInput.readInt("room no", true, row.getRoomNo()));
        row.setCheckInDate(ConsoleInput.readDate("check in date", true, row.getCheckInDate()));
        row.setNights(ConsoleInput.readShort("nights", true, row.getNights()));
        if (row.getBookingId() != null) {
            row.setCheckoutDate(ConsoleInput.readDate("checkout date", false, row.getCheckoutDate()));
        }
        if (row.getBookingId() != null) {
            row.setRoomVacated(ConsoleInput.readBoolean("room vacated", false, row.getRoomVacated()));
        }
        if (row.getBookingId() != null) {
            row.setPaymentCompleted(ConsoleInput.readBoolean("payment completed", false, row.getPaymentCompleted()));
        }
        if (row.getBookingId() != null) {
            row.setKeysReturned(ConsoleInput.readBoolean("keys returned", false, row.getKeysReturned()));
        }
        row.setCheckedInBy(ConsoleInput.readLong("checked in by", false, row.getCheckedInBy()));
        if (row.getBookingId() != null) {
            row.setCheckedOutBy(ConsoleInput.readLong("checked out by", false, row.getCheckedOutBy()));
        }
        return row;
    }

    private void printBookings(List<Booking> rows) {
        TablePrinter.print(
                new String[] {"booking_id", "booking_code", "guest_id", "room_no", "check_in_date", "nights", "checkout_date", "room_vacated", "payment_completed", "keys_returned", "checked_in_by", "checked_out_by"},
                rows,
                r -> new Object[] {r.getBookingId(), r.getBookingCode(), r.getGuestId(), r.getRoomNo(), r.getCheckInDate(), r.getNights(), r.getCheckoutDate(), r.getRoomVacated(), r.getPaymentCompleted(), r.getKeysReturned(), r.getCheckedInBy(), r.getCheckedOutBy()});
    }

    public void serviceRequestMenu() {
        CrudMenu.create("Service Requests", serviceRequestDao, this::printServiceRequests,
                        () -> ConsoleInput.readLong("request id", true, null),
                        ServiceRequest::new, this::readServiceRequest)
                .add("Find by booking", () -> printServiceRequests(serviceRequestDao.findByBooking(ConsoleInput.readLong("booking id", true, null))))
                .add("Link task", () -> MenuSupport.showChanged(serviceRequestDao.linkTask(ConsoleInput.readLong("request id", true, null), ConsoleInput.readLong("task id", true, null))))
                .show();
    }

    private ServiceRequest readServiceRequest(ServiceRequest row) {
        row.setBookingId(ConsoleInput.readLong("booking id", true, row.getBookingId()));
        row.setTemplateId(ConsoleInput.readLong("template id", true, row.getTemplateId()));
        row.setPriority(ConsoleInput.readEnum("priority", true, row.getPriority(), Priority.class));
        row.setDescription(ConsoleInput.readString("description", false, row.getDescription()));
        row.setTaskId(ConsoleInput.readLong("task id", false, row.getTaskId()));
        row.setCreatedBy(ConsoleInput.readLong("created by", false, row.getCreatedBy()));
        return row;
    }

    private void printServiceRequests(List<ServiceRequest> rows) {
        TablePrinter.print(
                new String[] {"request_id", "request_code", "booking_id", "template_id", "priority", "description", "task_id", "created_by", "created_at"},
                rows,
                r -> new Object[] {r.getRequestId(), r.getRequestCode(), r.getBookingId(), r.getTemplateId(), r.getPriority(), r.getDescription(), r.getTaskId(), r.getCreatedBy(), r.getCreatedAt()});
    }

    public void inspectionMenu() {
        CrudMenu.create("Inspections", inspectionDao, this::printInspections,
                        () -> ConsoleInput.readLong("inspection id", true, null),
                        Inspection::new, this::readInspection)
                .add("Find by room", () -> printInspections(inspectionDao.findByRoom(ConsoleInput.readInt("room no", true, null))))
                .show();
    }

    private Inspection readInspection(Inspection row) {
        row.setRoomNo(ConsoleInput.readInt("room no", true, row.getRoomNo()));
        row.setMissingTowels(ConsoleInput.readBoolean("missing towels", false, row.getMissingTowels()));
        row.setMissingToiletries(ConsoleInput.readBoolean("missing toiletries", false, row.getMissingToiletries()));
        row.setDamagedBedsheet(ConsoleInput.readBoolean("damaged bedsheet", false, row.getDamagedBedsheet()));
        row.setMinibarRefill(ConsoleInput.readBoolean("minibar refill", false, row.getMinibarRefill()));
        row.setMaintenanceIssue(ConsoleInput.readBoolean("maintenance issue", false, row.getMaintenanceIssue()));
        row.setRemarks(ConsoleInput.readString("remarks", false, row.getRemarks()));
        row.setInspectedBy(ConsoleInput.readLong("inspected by", false, row.getInspectedBy()));
        return row;
    }

    private void printInspections(List<Inspection> rows) {
        TablePrinter.print(
                new String[] {"inspection_id", "inspection_code", "room_no", "missing_towels", "missing_toiletries", "damaged_bedsheet", "minibar_refill", "maintenance_issue", "remarks", "inspected_by", "inspected_at"},
                rows,
                r -> new Object[] {r.getInspectionId(), r.getInspectionCode(), r.getRoomNo(), r.getMissingTowels(), r.getMissingToiletries(), r.getDamagedBedsheet(), r.getMinibarRefill(), r.getMaintenanceIssue(), r.getRemarks(), r.getInspectedBy(), r.getInspectedAt()});
    }
}
