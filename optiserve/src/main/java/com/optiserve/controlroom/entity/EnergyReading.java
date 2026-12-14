package com.optiserve.controlroom.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** One row of the energy_readings table. */
public class EnergyReading {

    private Long readingId;
    private Integer roomNo;
    private LocalDate readingDate;
    private BigDecimal consumptionKwh;
    private BigDecimal thresholdKwh;
    private String remarks;
    private Long recordedBy;
    private OffsetDateTime recordedAt;

    public Long getReadingId() {
        return readingId;
    }

    public void setReadingId(Long readingId) {
        this.readingId = readingId;
    }

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public LocalDate getReadingDate() {
        return readingDate;
    }

    public void setReadingDate(LocalDate readingDate) {
        this.readingDate = readingDate;
    }

    public BigDecimal getConsumptionKwh() {
        return consumptionKwh;
    }

    public void setConsumptionKwh(BigDecimal consumptionKwh) {
        this.consumptionKwh = consumptionKwh;
    }

    public BigDecimal getThresholdKwh() {
        return thresholdKwh;
    }

    public void setThresholdKwh(BigDecimal thresholdKwh) {
        this.thresholdKwh = thresholdKwh;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Long getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(Long recordedBy) {
        this.recordedBy = recordedBy;
    }

    public OffsetDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(OffsetDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String toString() {
        return "EnergyReading{"
                + "readingId=" + readingId
                + ", roomNo=" + roomNo
                + ", readingDate=" + readingDate
                + ", consumptionKwh=" + consumptionKwh
                + ", thresholdKwh=" + thresholdKwh
                + ", remarks=" + remarks
                + ", recordedBy=" + recordedBy
                + ", recordedAt=" + recordedAt
                + "}";
    }
}
