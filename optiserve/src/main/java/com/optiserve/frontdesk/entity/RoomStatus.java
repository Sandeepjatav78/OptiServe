package com.optiserve.frontdesk.entity;

/** Allowed values, the same as the CHECK rule in the database. */
public enum RoomStatus {
    AVAILABLE,
    OCCUPIED,
    CLEANING,
    INSPECTION_PENDING,
    MAINTENANCE
}
