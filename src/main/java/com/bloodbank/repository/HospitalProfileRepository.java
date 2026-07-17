package com.bloodbank.repository;

import com.bloodbank.model.HospitalProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HospitalProfileRepository extends JpaRepository<HospitalProfile, Long> {
}
