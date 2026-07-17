package com.bloodbank.repository;

import com.bloodbank.model.DonorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DonorProfileRepository extends JpaRepository<DonorProfile, Long> {
    List<DonorProfile> findByBloodGroupAndIsAvailableTrueAndUserLocationIgnoreCase(String bloodGroup, String location);
    List<DonorProfile> findByBloodGroupAndIsAvailableTrue(String bloodGroup);
}
