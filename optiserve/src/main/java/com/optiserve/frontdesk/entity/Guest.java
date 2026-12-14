package com.optiserve.frontdesk.entity;

/** One row of the guests table. */
public class Guest {

    private Long guestId;
    private String fullName;
    private String mobile;
    private ProofType proofType;
    private String idNumber;

    public Long getGuestId() {
        return guestId;
    }

    public void setGuestId(Long guestId) {
        this.guestId = guestId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public ProofType getProofType() {
        return proofType;
    }

    public void setProofType(ProofType proofType) {
        this.proofType = proofType;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String toString() {
        return "Guest{"
                + "guestId=" + guestId
                + ", fullName=" + fullName
                + ", mobile=" + mobile
                + ", proofType=" + proofType
                + ", idNumber=" + idNumber
                + "}";
    }
}
