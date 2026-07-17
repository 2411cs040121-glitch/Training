package com.bloodbank.service;

import com.bloodbank.model.*;
import com.bloodbank.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private BloodRequestRepository requestRepository;

    @Autowired
    private DonationRecordRepository donationRecordRepository;

    @Autowired
    private DonorProfileRepository donorProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InventoryService inventoryService;

    public List<BloodRequest> getAllRequests() {
        return requestRepository.findAllByOrderByIdDesc();
    }

    public List<DonationRecord> getAllDonations() {
        return donationRecordRepository.findAllByOrderByIdDesc();
    }

    @Transactional
    public BloodRequest updateRequestStatus(Long requestId, String status, String remarks) {
        Optional<BloodRequest> reqOpt = requestRepository.findById(requestId);
        if (reqOpt.isPresent()) {
            BloodRequest req = reqOpt.get();
            String prevStatus = req.getStatus();

            if (status.equalsIgnoreCase("APPROVED") || status.equalsIgnoreCase("FULFILLED")) {
                // If it was not already approved/fulfilled, we must deduct stock
                if (!prevStatus.equalsIgnoreCase("APPROVED") && !prevStatus.equalsIgnoreCase("FULFILLED")) {
                    boolean success = inventoryService.deductUnits(req.getBloodGroup(), req.getUnits());
                    if (!success) {
                        throw new IllegalArgumentException("Insufficient blood units in stock for group: " + req.getBloodGroup());
                    }
                }
            } else if (status.equalsIgnoreCase("REJECTED") || status.equalsIgnoreCase("PENDING")) {
                // If transitioning back from approved/fulfilled, we return stock
                if (prevStatus.equalsIgnoreCase("APPROVED") || prevStatus.equalsIgnoreCase("FULFILLED")) {
                    inventoryService.addUnits(req.getBloodGroup(), req.getUnits());
                }
            }

            req.setStatus(status.toUpperCase());
            if (remarks != null) {
                req.setRemarks(remarks);
            }
            return requestRepository.save(req);
        }
        throw new IllegalArgumentException("Request not found: " + requestId);
    }

    @Transactional
    public DonationRecord updateDonationStatus(Long donationId, String status) {
        Optional<DonationRecord> donOpt = donationRecordRepository.findById(donationId);
        if (donOpt.isPresent()) {
            DonationRecord record = donOpt.get();
            String prevStatus = record.getStatus();

            if (status.equalsIgnoreCase("COMPLETED") && !prevStatus.equalsIgnoreCase("COMPLETED")) {
                // Find donor profile to get the blood group
                Optional<DonorProfile> donorProfileOpt = donorProfileRepository.findById(record.getDonor().getId());
                if (donorProfileOpt.isPresent()) {
                    String bloodGroup = donorProfileOpt.get().getBloodGroup();
                    inventoryService.addUnits(bloodGroup, record.getUnits());
                } else {
                    throw new IllegalArgumentException("Donor profile not found for donor user: " + record.getDonor().getId());
                }
            } else if (!status.equalsIgnoreCase("COMPLETED") && prevStatus.equalsIgnoreCase("COMPLETED")) {
                // Revert donation - deduct units from inventory
                Optional<DonorProfile> donorProfileOpt = donorProfileRepository.findById(record.getDonor().getId());
                if (donorProfileOpt.isPresent()) {
                    String bloodGroup = donorProfileOpt.get().getBloodGroup();
                    inventoryService.deductUnits(bloodGroup, record.getUnits());
                }
            }

            record.setStatus(status.toUpperCase());
            return donationRecordRepository.save(record);
        }
        throw new IllegalArgumentException("Donation record not found: " + donationId);
    }

    public Map<String, Object> getReports() {
        Map<String, Object> reports = new HashMap<>();

        long totalDonors = userRepository.findByRole("DONOR").size();
        long totalHospitals = userRepository.findByRole("HOSPITAL").size();
        long totalRequests = requestRepository.count();
        long pendingRequests = requestRepository.findAll().stream().filter(r -> r.getStatus().equals("PENDING")).count();
        long approvedRequests = requestRepository.findAll().stream().filter(r -> r.getStatus().equals("APPROVED") || r.getStatus().equals("FULFILLED")).count();

        reports.put("totalDonors", totalDonors);
        reports.put("totalHospitals", totalHospitals);
        reports.put("totalRequests", totalRequests);
        reports.put("pendingRequests", pendingRequests);
        reports.put("approvedRequests", approvedRequests);

        // Fetch current inventory overview
        List<BloodInventory> inventory = inventoryService.getAllInventory();
        reports.put("inventory", inventory);

        return reports;
    }
}
