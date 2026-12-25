package com.optiserve.console.menu;

import com.optiserve.auth.bo.Session;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.common.util.Validation;
import com.optiserve.frontdesk.bo.BookingBO;
import com.optiserve.frontdesk.bo.InspectionBO;
import com.optiserve.frontdesk.bo.ServiceRequestBO;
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
import com.optiserve.frontdesk.entity.ServiceRequest;
import com.optiserve.task.entity.Task;

import java.util.List;

/** Console menu for the Front Desk tables. */
public class FrontDeskMenu {

    private final RoomDao roomDao;
    private final GuestDao guestDao;
    private final BookingDao bookingDao;
    private final ServiceRequestDao serviceRequestDao;
    private final InspectionDao inspectionDao;
    private final BookingBO bookingBO;
    private final ServiceRequestBO serviceRequestBO;
    private final InspectionBO inspectionBO;

    public FrontDeskMenu(RoomDao roomDao, GuestDao guestDao, BookingDao bookingDao, ServiceRequestDao serviceRequestDao,
                         InspectionDao inspectionDao, BookingBO bookingBO, ServiceRequestBO serviceRequestBO, InspectionBO inspectionBO) {
        this.roomDao = roomDao;
        this.guestDao = guestDao;
        this.bookingDao = bookingDao;
        this.serviceRequestDao = serviceRequestDao;
        this.inspectionDao = inspectionDao;
        this.bookingBO = bookingBO;
        this.serviceRequestBO = serviceRequestBO;
        this.inspectionBO = inspectionBO;
    }

    /** Room status is only shown here. It changes through check-in, check-out, cleaning and inspection. */
    public void roomMenu() {
        new Menu("Rooms")
                .add("List all", () -> printRooms(roomDao.findAll()))
                .add("Find by room no", () -> MenuSupport.showOne(roomDao.findById(ConsoleInput.readInt("room no", true, null)), this::printRooms))
                .add("Find by floor", () -> printRooms(roomDao.findByFloor(ConsoleInput.readShort("floor no", true, null))))
                .add("Find by status", () -> printRooms(roomDao.findByStatus(ConsoleInput.readEnum("status", true, null, RoomStatus.class))))
                .show();
    }

    /** One line about the task that a business action created. */
    private String describeNewTask(Task task) {
        if (task.getAssignedEmployeeId() == null) {
            return "Task " + task.getTaskCode() + " created. No employee is free yet, so it is Pending.";
        }
        return "Task " + task.getTaskCode() + " created and assigned to employee id " + task.getAssignedEmployeeId() + ".";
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

    public void bookingMenu(Session session) {
        new Menu("Check-In / Check-Out")
                .add("Check in a guest", () -> checkIn(session))
                .add("Check out a guest", () -> checkOut(session))
                .add("Open bookings", () -> printBookings(bookingDao.findOpen()))
                .add("List all bookings", () -> printBookings(bookingDao.findAll()))
                .add("Find by booking code", () -> MenuSupport.showOne(bookingDao.findByBookingCode(ConsoleInput.readString("booking code", true, null)), this::printBookings))
                .add("Open booking of a room", () -> MenuSupport.showOne(bookingDao.findOpenByRoom(ConsoleInput.readInt("room no", true, null)), this::printBookings))
                .show();
    }

    private void checkIn(Session session) {
        Long guestId = ConsoleInput.readLong("guest id", true, null);
        Integer roomNo = ConsoleInput.readInt("room no", true, null);
        Short nights = ConsoleInput.readShort("nights", true, null);

        Booking booking = bookingBO.checkIn(guestId, roomNo, nights, session.userId());

        System.out.println("Checked in. Booking " + booking.getBookingCode() + ", room " + booking.getRoomNo() + " is now OCCUPIED.");
    }

    private void checkOut(Session session) {
        String bookingCode = ConsoleInput.readString("booking code", true, null);
        Booking booking = bookingDao.findByBookingCode(bookingCode).orElse(null);
        if (booking == null) {
            MenuSupport.notFound();
            return;
        }
        boolean roomVacated = ConsoleInput.readBoolean("room vacated", true, null);
        boolean paymentCompleted = ConsoleInput.readBoolean("payment completed", true, null);
        boolean keysReturned = ConsoleInput.readBoolean("keys returned", true, null);

        Task cleaning = bookingBO.checkOut(booking.getBookingId(), roomVacated, paymentCompleted, keysReturned, session.userId());

        System.out.println("Checked out. Room " + booking.getRoomNo() + " is now CLEANING.");
        System.out.println(describeNewTask(cleaning));
    }

    private void printBookings(List<Booking> rows) {
        TablePrinter.print(
                new String[] {"booking_id", "booking_code", "guest_id", "room_no", "check_in_date", "nights", "checkout_date", "room_vacated", "payment_completed", "keys_returned", "checked_in_by", "checked_out_by"},
                rows,
                r -> new Object[] {r.getBookingId(), r.getBookingCode(), r.getGuestId(), r.getRoomNo(), r.getCheckInDate(), r.getNights(), r.getCheckoutDate(), r.getRoomVacated(), r.getPaymentCompleted(), r.getKeysReturned(), r.getCheckedInBy(), r.getCheckedOutBy()});
    }

    public void serviceRequestMenu(Session session) {
        new Menu("Service Requests")
                .add("New service request", () -> newServiceRequest(session))
                .add("List all", () -> printServiceRequests(serviceRequestDao.findAll()))
                .add("Find by request id", () -> MenuSupport.showOne(serviceRequestDao.findById(ConsoleInput.readLong("request id", true, null)), this::printServiceRequests))
                .add("Find by booking", () -> printServiceRequests(serviceRequestDao.findByBooking(ConsoleInput.readLong("booking id", true, null))))
                .show();
    }

    private void newServiceRequest(Session session) {
        Long bookingId = ConsoleInput.readLong("booking id", true, null);
        Long templateId = ConsoleInput.readLong("request type (task template id)", true, null);
        Priority priority = ConsoleInput.readEnum("priority (empty = default of the type)", false, null, Priority.class);
        String description = ConsoleInput.readString("description", true, null, Validation::description);

        ServiceRequest request = serviceRequestBO.create(bookingId, templateId, priority, description, session.userId());

        System.out.println("Request " + request.getRequestCode() + " saved and linked to task id " + request.getTaskId() + ".");
    }

    private void printServiceRequests(List<ServiceRequest> rows) {
        TablePrinter.print(
                new String[] {"request_id", "request_code", "booking_id", "template_id", "priority", "description", "task_id", "created_by", "created_at"},
                rows,
                r -> new Object[] {r.getRequestId(), r.getRequestCode(), r.getBookingId(), r.getTemplateId(), r.getPriority(), r.getDescription(), r.getTaskId(), r.getCreatedBy(), r.getCreatedAt()});
    }

    public void inspectionMenu(Session session) {
        new Menu("Room Inspection")
                .add("Rooms waiting for inspection", () -> printRooms(roomDao.findByStatus(RoomStatus.INSPECTION_PENDING)))
                .add("Inspect a room", () -> inspectRoom(session))
                .add("List all inspections", () -> printInspections(inspectionDao.findAll()))
                .add("Find by room", () -> printInspections(inspectionDao.findByRoom(ConsoleInput.readInt("room no", true, null))))
                .show();
    }

    private void inspectRoom(Session session) {
        Inspection saved = inspectionBO.record(readInspection(new Inspection()), session.userId());

        Room room = roomDao.findById(saved.getRoomNo()).orElseThrow();
        System.out.println("Inspection " + saved.getInspectionCode() + " saved. Room " + room.getRoomNo() + " is now " + room.getStatus() + ".");
    }

    private Inspection readInspection(Inspection row) {
        row.setRoomNo(ConsoleInput.readInt("room no", true, row.getRoomNo()));
        row.setMissingTowels(ConsoleInput.readBoolean("missing towels", false, row.getMissingTowels()));
        row.setMissingToiletries(ConsoleInput.readBoolean("missing toiletries", false, row.getMissingToiletries()));
        row.setDamagedBedsheet(ConsoleInput.readBoolean("damaged bedsheet", false, row.getDamagedBedsheet()));
        row.setMinibarRefill(ConsoleInput.readBoolean("minibar refill", false, row.getMinibarRefill()));
        row.setMaintenanceIssue(ConsoleInput.readBoolean("maintenance issue", false, row.getMaintenanceIssue()));
        row.setRemarks(ConsoleInput.readString("remarks", false, row.getRemarks()));
        return row;
    }

    private void printInspections(List<Inspection> rows) {
        TablePrinter.print(
                new String[] {"inspection_id", "inspection_code", "room_no", "missing_towels", "missing_toiletries", "damaged_bedsheet", "minibar_refill", "maintenance_issue", "remarks", "inspected_by", "inspected_at"},
                rows,
                r -> new Object[] {r.getInspectionId(), r.getInspectionCode(), r.getRoomNo(), r.getMissingTowels(), r.getMissingToiletries(), r.getDamagedBedsheet(), r.getMinibarRefill(), r.getMaintenanceIssue(), r.getRemarks(), r.getInspectedBy(), r.getInspectedAt()});
    }
}
