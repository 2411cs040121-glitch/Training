package com.bloodbank.model;

import jakarta.persistence.*;

@Entity
@Table(name = "donor_profiles")
public class DonorProfile {

    @Id
    private Long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String bloodGroup;

    private Integer age;
    private String gender;
    private Boolean isAvailable = true;
    private String lastDonationDate;

    public DonorProfile() {
    }

    public DonorProfile(User user, String bloodGroup, Integer age, String gender, Boolean isAvailable, String lastDonationDate) {
        this.user = user;
        this.bloodGroup = bloodGroup;
        this.age = age;
        this.gender = gender;
        this.isAvailable = isAvailable;
        this.lastDonationDate = lastDonationDate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public String getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(String lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }
}
