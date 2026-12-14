package com.optiserve.inventory.entity;

import java.time.OffsetDateTime;

/** One row of the internal_requests table. */
public class InternalRequest {

    private Long requestId;
    private String requestCode;
    private Long itemId;
    private Integer qtyRequested;
    private Short floorNo;
    private String reason;
    private Long inspectionId;
    private Long requestedBy;
    private OffsetDateTime requestedAt;
    private Decision decision;
    private Integer qtyApproved;
    private Long decidedBy;
    private OffsetDateTime decidedAt;
    private Long deliveryTaskId;

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Integer getQtyRequested() {
        return qtyRequested;
    }

    public void setQtyRequested(Integer qtyRequested) {
        this.qtyRequested = qtyRequested;
    }

    public Short getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Short floorNo) {
        this.floorNo = floorNo;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Long getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(Long requestedBy) {
        this.requestedBy = requestedBy;
    }

    public OffsetDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(OffsetDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public Decision getDecision() {
        return decision;
    }

    public void setDecision(Decision decision) {
        this.decision = decision;
    }

    public Integer getQtyApproved() {
        return qtyApproved;
    }

    public void setQtyApproved(Integer qtyApproved) {
        this.qtyApproved = qtyApproved;
    }

    public Long getDecidedBy() {
        return decidedBy;
    }

    public void setDecidedBy(Long decidedBy) {
        this.decidedBy = decidedBy;
    }

    public OffsetDateTime getDecidedAt() {
        return decidedAt;
    }

    public void setDecidedAt(OffsetDateTime decidedAt) {
        this.decidedAt = decidedAt;
    }

    public Long getDeliveryTaskId() {
        return deliveryTaskId;
    }

    public void setDeliveryTaskId(Long deliveryTaskId) {
        this.deliveryTaskId = deliveryTaskId;
    }

    public String toString() {
        return "InternalRequest{"
                + "requestId=" + requestId
                + ", requestCode=" + requestCode
                + ", itemId=" + itemId
                + ", qtyRequested=" + qtyRequested
                + ", floorNo=" + floorNo
                + ", reason=" + reason
                + ", inspectionId=" + inspectionId
                + ", requestedBy=" + requestedBy
                + ", requestedAt=" + requestedAt
                + ", decision=" + decision
                + ", qtyApproved=" + qtyApproved
                + ", decidedBy=" + decidedBy
                + ", decidedAt=" + decidedAt
                + ", deliveryTaskId=" + deliveryTaskId
                + "}";
    }
}
