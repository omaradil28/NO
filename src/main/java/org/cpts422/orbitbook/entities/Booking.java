package org.cpts422.orbitbook.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Booking {

    @Id
    @GeneratedValue
    private Long id;

    private String customerName;

    @ManyToOne
    private Launch launch;

    @ManyToOne
    private User user;

    private double massKg;

    private int sizeUnits;

    private boolean insured;

    private boolean exportControlled;

    private boolean hazardousMaterial;

    @Enumerated(EnumType.STRING)
    private ComplianceStatus complianceStatus = ComplianceStatus.NOT_REQUIRED;

    private LocalDateTime complianceReviewDeadline;

    // LEO or GTO
    private String orbit;

    private LocalDate bookingDate;

    private double totalPrice;

    private double depositAmount;

    private double amountPaid;

    private LocalDate balanceDueDate;

    // PENDING, PAID, CANCELLED or COMPLETED
    private String status;

    private String manifestStatus = "AWAITING_REVIEW";

    private double refundAmount;

    public Booking() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Launch getLaunch() {
        return launch;
    }

    public void setLaunch(Launch launch) {
        this.launch = launch;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public double getMassKg() {
        return massKg;
    }

    public void setMassKg(double massKg) {
        this.massKg = massKg;
    }

    public int getSizeUnits() {
        return sizeUnits;
    }

    public void setSizeUnits(int sizeUnits) {
        this.sizeUnits = sizeUnits;
    }

    public boolean isInsured() {
        return insured;
    }

    public void setInsured(boolean insured) {
        this.insured = insured;
    }

    public boolean isExportControlled() {
        return exportControlled;
    }

    public void setExportControlled(boolean exportControlled) {
        this.exportControlled = exportControlled;
    }

    public boolean isHazardousMaterial() {
        return hazardousMaterial;
    }

    public void setHazardousMaterial(boolean hazardousMaterial) {
        this.hazardousMaterial = hazardousMaterial;
    }

    public ComplianceStatus getComplianceStatus() {
        return complianceStatus;
    }

    public void setComplianceStatus(ComplianceStatus complianceStatus) {
        this.complianceStatus = complianceStatus;
    }

    public LocalDateTime getComplianceReviewDeadline() {
        return complianceReviewDeadline;
    }

    public void setComplianceReviewDeadline(LocalDateTime complianceReviewDeadline) {
        this.complianceReviewDeadline = complianceReviewDeadline;
    }

    public String getOrbit() {
        return orbit;
    }

    public void setOrbit(String orbit) {
        this.orbit = orbit;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(double depositAmount) {
        this.depositAmount = depositAmount;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public LocalDate getBalanceDueDate() {
        return balanceDueDate;
    }

    public void setBalanceDueDate(LocalDate balanceDueDate) {
        this.balanceDueDate = balanceDueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(double refundAmount) {
        this.refundAmount = refundAmount;
    }

        public String getManifestStatus() {
        return manifestStatus;
    }

    public void setManifestStatus(String manifestStatus) {
        this.manifestStatus = manifestStatus;
    }
}
