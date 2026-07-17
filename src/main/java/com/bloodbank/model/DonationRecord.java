package com.bloodbank.model;

import jakarta.persistence.*;

@Entity
@Table(name = "donation_records")
public class DonationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "donor_id", nullable = false)
    private User donor;

    @Column(nullable = false)
    private Integer units;

    @Column(nullable = false)
    private String donationDate;

    @Column(nullable = false)
    private String status = "PENDING"; // "PENDING", "COMPLETED", "REJECTED"

    private String clinicName;

    public DonationRecord() {
    }

    public DonationRecord(User donor, Integer units, String donationDate, String status, String clinicName) {
        this.donor = donor;
        this.units = units;
        this.donationDate = donationDate;
        this.status = status;
        this.clinicName = clinicName;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getDonor() {
        return donor;
    }

    public void setDonor(User donor) {
        this.donor = donor;
    }

    public Integer getUnits() {
        return units;
    }

    public void setUnits(Integer units) {
        this.units = units;
    }

    public String getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(String donationDate) {
        this.donationDate = donationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getClinicName() {
        return clinicName;
    }

    public void setClinicName(String clinicName) {
        this.clinicName = clinicName;
    }
}
