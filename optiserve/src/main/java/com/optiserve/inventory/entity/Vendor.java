package com.optiserve.inventory.entity;

/** One row of the vendors table. */
public class Vendor {

    private Long vendorId;
    private String name;
    private Sector sector;
    private String contactPerson;
    private String phone;
    private Short leadDays;

    public Long getVendorId() {
        return vendorId;
    }

    public void setVendorId(Long vendorId) {
        this.vendorId = vendorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Short getLeadDays() {
        return leadDays;
    }

    public void setLeadDays(Short leadDays) {
        this.leadDays = leadDays;
    }

    public String toString() {
        return "Vendor{"
                + "vendorId=" + vendorId
                + ", name=" + name
                + ", sector=" + sector
                + ", contactPerson=" + contactPerson
                + ", phone=" + phone
                + ", leadDays=" + leadDays
                + "}";
    }
}
