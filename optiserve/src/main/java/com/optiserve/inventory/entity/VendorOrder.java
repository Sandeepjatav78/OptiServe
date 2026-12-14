package com.optiserve.inventory.entity;

import java.time.OffsetDateTime;

/** One row of the vendor_orders table. */
public class VendorOrder {

    private Long orderId;
    private String orderCode;
    private Long itemId;
    private Long vendorId;
    private OrderType orderType;
    private Integer qtyOrdered;
    private Integer qtyReceived;
    private Long createdBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime vendorAssignedAt;
    private OffsetDateTime processingAt;
    private OffsetDateTime deliveredAt;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Long getVendorId() {
        return vendorId;
    }

    public void setVendorId(Long vendorId) {
        this.vendorId = vendorId;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    public Integer getQtyOrdered() {
        return qtyOrdered;
    }

    public void setQtyOrdered(Integer qtyOrdered) {
        this.qtyOrdered = qtyOrdered;
    }

    public Integer getQtyReceived() {
        return qtyReceived;
    }

    public void setQtyReceived(Integer qtyReceived) {
        this.qtyReceived = qtyReceived;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getVendorAssignedAt() {
        return vendorAssignedAt;
    }

    public void setVendorAssignedAt(OffsetDateTime vendorAssignedAt) {
        this.vendorAssignedAt = vendorAssignedAt;
    }

    public OffsetDateTime getProcessingAt() {
        return processingAt;
    }

    public void setProcessingAt(OffsetDateTime processingAt) {
        this.processingAt = processingAt;
    }

    public OffsetDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(OffsetDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public String toString() {
        return "VendorOrder{"
                + "orderId=" + orderId
                + ", orderCode=" + orderCode
                + ", itemId=" + itemId
                + ", vendorId=" + vendorId
                + ", orderType=" + orderType
                + ", qtyOrdered=" + qtyOrdered
                + ", qtyReceived=" + qtyReceived
                + ", createdBy=" + createdBy
                + ", createdAt=" + createdAt
                + ", vendorAssignedAt=" + vendorAssignedAt
                + ", processingAt=" + processingAt
                + ", deliveredAt=" + deliveredAt
                + "}";
    }
}
