package com.optiserve.inventory.entity;

/** One row of the floor_stock table. */
public class FloorStock {

    private Long itemId;
    private Short floorNo;
    private Integer qty;

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Short getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Short floorNo) {
        this.floorNo = floorNo;
    }

    public Integer getQty() {
        return qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public String toString() {
        return "FloorStock{"
                + "itemId=" + itemId
                + ", floorNo=" + floorNo
                + ", qty=" + qty
                + "}";
    }
}
