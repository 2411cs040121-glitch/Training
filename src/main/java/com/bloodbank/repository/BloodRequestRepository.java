package com.bloodbank.repository;

import com.bloodbank.model.BloodRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    List<BloodRequest> findByHospitalId(Long hospitalId);
    List<BloodRequest> findByHospitalIdOrderByIdDesc(Long hospitalId);
    List<BloodRequest> findAllByOrderByIdDesc();
}
