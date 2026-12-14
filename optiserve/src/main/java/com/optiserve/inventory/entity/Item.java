package com.optiserve.inventory.entity;

/** One row of the items table. */
public class Item {

    private Long itemId;
    private String itemCode;
    private String name;
    private Sector category;
    private Unit unit;
    private Integer centralQty;
    private Integer minThreshold;
    private Integer floorParLevel;

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Sector getCategory() {
        return category;
    }

    public void setCategory(Sector category) {
        this.category = category;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public Integer getCentralQty() {
        return centralQty;
    }

    public void setCentralQty(Integer centralQty) {
        this.centralQty = centralQty;
    }

    public Integer getMinThreshold() {
        return minThreshold;
    }

    public void setMinThreshold(Integer minThreshold) {
        this.minThreshold = minThreshold;
    }

    public Integer getFloorParLevel() {
        return floorParLevel;
    }

    public void setFloorParLevel(Integer floorParLevel) {
        this.floorParLevel = floorParLevel;
    }

    public String toString() {
        return "Item{"
                + "itemId=" + itemId
                + ", itemCode=" + itemCode
                + ", name=" + name
                + ", category=" + category
                + ", unit=" + unit
                + ", centralQty=" + centralQty
                + ", minThreshold=" + minThreshold
                + ", floorParLevel=" + floorParLevel
                + "}";
    }
}
