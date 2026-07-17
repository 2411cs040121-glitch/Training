package com.bloodbank.service;

import com.bloodbank.model.BloodRequest;
import com.bloodbank.model.User;
import com.bloodbank.repository.BloodRequestRepository;
import com.bloodbank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class HospitalService {

    @Autowired
    private BloodRequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public BloodRequest requestBlood(Long hospitalId, String bloodGroup, Integer units, String urgency, String remarks) {
        Optional<User> userOpt = userRepository.findById(hospitalId);
        if (userOpt.isPresent() && "HOSPITAL".equalsIgnoreCase(userOpt.get().getRole())) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String requestDate = dtf.format(LocalDateTime.now());

            BloodRequest request = new BloodRequest(
                userOpt.get(),
                bloodGroup.toUpperCase(),
                units,
                urgency.toUpperCase(),
                "PENDING",
                requestDate,
                remarks
            );
            return requestRepository.save(request);
        }
        throw new IllegalArgumentException("Invalid hospital user ID: " + hospitalId);
    }

    public List<BloodRequest> getRequestHistory(Long hospitalId) {
        return requestRepository.findByHospitalIdOrderByIdDesc(hospitalId);
    }
}
