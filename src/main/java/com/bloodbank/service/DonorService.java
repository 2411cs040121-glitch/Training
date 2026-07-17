package com.bloodbank.service;

import com.bloodbank.model.DonationRecord;
import com.bloodbank.model.DonorProfile;
import com.bloodbank.model.User;
import com.bloodbank.repository.DonationRecordRepository;
import com.bloodbank.repository.DonorProfileRepository;
import com.bloodbank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DonorService {

    @Autowired
    private DonorProfileRepository donorProfileRepository;

    @Autowired
    private DonationRecordRepository donationRecordRepository;

    @Autowired
    private UserRepository userRepository;

    public Optional<DonorProfile> getProfile(Long userId) {
        return donorProfileRepository.findById(userId);
    }

    @Transactional
    public DonorProfile updateProfile(Long userId, String bloodGroup, Integer age, String gender, Boolean isAvailable, String lastDonationDate) {
        Optional<DonorProfile> profileOpt = donorProfileRepository.findById(userId);
        if (profileOpt.isPresent()) {
            DonorProfile profile = profileOpt.get();
            if (bloodGroup != null) profile.setBloodGroup(bloodGroup);
            if (age != null) profile.setAge(age);
            if (gender != null) profile.setGender(gender);
            if (isAvailable != null) profile.setIsAvailable(isAvailable);
            if (lastDonationDate != null) profile.setLastDonationDate(lastDonationDate);
            return donorProfileRepository.save(profile);
        }
        throw new IllegalArgumentException("Donor profile not found for user: " + userId);
    }

    @Transactional
    public DonationRecord addDonation(Long userId, Integer units, String date, String clinicName) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent() && "DONOR".equalsIgnoreCase(userOpt.get().getRole())) {
            DonationRecord record = new DonationRecord(
                userOpt.get(),
                units,
                date,
                "PENDING", // Donation requires Admin completion / approval to count towards inventory
                clinicName
            );

            // Update last donation date in profile
            Optional<DonorProfile> profileOpt = donorProfileRepository.findById(userId);
            if (profileOpt.isPresent()) {
                DonorProfile profile = profileOpt.get();
                profile.setLastDonationDate(date);
                donorProfileRepository.save(profile);
            }

            return donationRecordRepository.save(record);
        }
        throw new IllegalArgumentException("Invalid donor user ID");
    }

    public List<DonationRecord> getDonationHistory(Long userId) {
        return donationRecordRepository.findByDonorIdOrderByIdDesc(userId);
    }

    public List<DonorProfile> searchDonors(String bloodGroup, String location) {
        if (location == null || location.trim().isEmpty()) {
            return donorProfileRepository.findByBloodGroupAndIsAvailableTrue(bloodGroup);
        }
        return donorProfileRepository.findByBloodGroupAndIsAvailableTrueAndUserLocationIgnoreCase(bloodGroup, location.trim());
    }

    public List<DonorProfile> getAllDonors() {
        return donorProfileRepository.findAll();
    }
}
