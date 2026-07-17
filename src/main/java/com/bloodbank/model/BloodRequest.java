package com.bloodbank.model;

import jakarta.persistence.*;

@Entity
@Table(name = "blood_requests")
public class BloodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "hospital_id", nullable = false)
    private User hospital;

    @Column(nullable = false)
    private String bloodGroup;

    @Column(nullable = false)
    private Integer units;

    @Column(nullable = false)
    private String urgency; // "LOW", "MEDIUM", "HIGH"

    @Column(nullable = false)
    private String status = "PENDING"; // "PENDING", "APPROVED", "REJECTED", "FULFILLED"

    private String requestDate;
    private String remarks;

    public BloodRequest() {
    }

    public BloodRequest(User hospital, String bloodGroup, Integer units, String urgency, String status, String requestDate, String remarks) {
        this.hospital = hospital;
        this.bloodGroup = bloodGroup;
        this.units = units;
        this.urgency = urgency;
        this.status = status;
        this.requestDate = requestDate;
        this.remarks = remarks;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getHospital() {
        return hospital;
    }

    public void setHospital(User hospital) {
        this.hospital = hospital;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Integer getUnits() {
        return units;
    }

    public void setUnits(Integer units) {
        this.units = units;
    }

    public String getUrgency() {
        return urgency;
    }

    public void setUrgency(String urgency) {
        this.urgency = urgency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
