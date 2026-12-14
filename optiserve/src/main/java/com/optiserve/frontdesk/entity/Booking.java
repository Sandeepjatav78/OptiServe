package com.optiserve.frontdesk.entity;

import java.time.LocalDate;

/** One row of the bookings table. */
public class Booking {

    private Long bookingId;
    private String bookingCode;
    private Long guestId;
    private Integer roomNo;
    private LocalDate checkInDate;
    private Short nights;
    private LocalDate checkoutDate;
    private Boolean roomVacated;
    private Boolean paymentCompleted;
    private Boolean keysReturned;
    private Long checkedInBy;
    private Long checkedOutBy;

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public Long getGuestId() {
        return guestId;
    }

    public void setGuestId(Long guestId) {
        this.guestId = guestId;
    }

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public Short getNights() {
        return nights;
    }

    public void setNights(Short nights) {
        this.nights = nights;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public void setCheckoutDate(LocalDate checkoutDate) {
        this.checkoutDate = checkoutDate;
    }

    public Boolean getRoomVacated() {
        return roomVacated;
    }

    public void setRoomVacated(Boolean roomVacated) {
        this.roomVacated = roomVacated;
    }

    public Boolean getPaymentCompleted() {
        return paymentCompleted;
    }

    public void setPaymentCompleted(Boolean paymentCompleted) {
        this.paymentCompleted = paymentCompleted;
    }

    public Boolean getKeysReturned() {
        return keysReturned;
    }

    public void setKeysReturned(Boolean keysReturned) {
        this.keysReturned = keysReturned;
    }

    public Long getCheckedInBy() {
        return checkedInBy;
    }

    public void setCheckedInBy(Long checkedInBy) {
        this.checkedInBy = checkedInBy;
    }

    public Long getCheckedOutBy() {
        return checkedOutBy;
    }

    public void setCheckedOutBy(Long checkedOutBy) {
        this.checkedOutBy = checkedOutBy;
    }

    public String toString() {
        return "Booking{"
                + "bookingId=" + bookingId
                + ", bookingCode=" + bookingCode
                + ", guestId=" + guestId
                + ", roomNo=" + roomNo
                + ", checkInDate=" + checkInDate
                + ", nights=" + nights
                + ", checkoutDate=" + checkoutDate
                + ", roomVacated=" + roomVacated
                + ", paymentCompleted=" + paymentCompleted
                + ", keysReturned=" + keysReturned
                + ", checkedInBy=" + checkedInBy
                + ", checkedOutBy=" + checkedOutBy
                + "}";
    }
}
