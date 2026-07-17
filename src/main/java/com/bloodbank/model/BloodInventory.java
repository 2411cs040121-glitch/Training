package com.bloodbank.model;

import jakarta.persistence.*;

@Entity
@Table(name = "blood_inventories")
public class BloodInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String bloodGroup; // "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"

    @Column(nullable = false)
    private Integer units = 0;

    public BloodInventory() {
    }

    public BloodInventory(String bloodGroup, Integer units) {
        this.bloodGroup = bloodGroup;
        this.units = units;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
