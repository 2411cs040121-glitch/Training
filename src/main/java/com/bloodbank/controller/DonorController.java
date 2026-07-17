package com.bloodbank.controller;

import com.bloodbank.model.DonationRecord;
import com.bloodbank.model.DonorProfile;
import com.bloodbank.model.User;
import com.bloodbank.service.DonorService;
import com.bloodbank.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/donor")
@CrossOrigin(origins = "*")
public class DonorController {

    @Autowired
    private DonorService donorService;

    @Autowired
    private SessionService sessionService;

    private ResponseEntity<?> checkAuth(String token) {
        User user = sessionService.getUser(token);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired or invalid");
        }
        if (!"DONOR".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied. Donors only.");
        }
        return null;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        User user = sessionService.getUser(token);
        Optional<DonorProfile> profileOpt = donorService.getProfile(user.getId());
        if (profileOpt.isPresent()) {
            return ResponseEntity.ok(profileOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Donor profile not found");
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Map<String, Object> body) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        User user = sessionService.getUser(token);
        try {
            String bloodGroup = (String) body.get("bloodGroup");
            Integer age = body.get("age") != null ? Integer.parseInt(body.get("age").toString()) : null;
            String gender = (String) body.get("gender");
            Boolean isAvailable = body.get("isAvailable") != null ? Boolean.parseBoolean(body.get("isAvailable").toString()) : null;
            String lastDonationDate = (String) body.get("lastDonationDate");

            DonorProfile profile = donorService.updateProfile(user.getId(), bloodGroup, age, gender, isAvailable, lastDonationDate);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to update profile: " + e.getMessage());
        }
    }

    @PostMapping("/donate")
    public ResponseEntity<?> donate(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Map<String, Object> body) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        User user = sessionService.getUser(token);
        try {
            Integer units = Integer.parseInt(body.get("units").toString());
            String donationDate = (String) body.get("donationDate");
            String clinicName = (String) body.get("clinicName");

            DonationRecord record = donorService.addDonation(user.getId(), units, donationDate, clinicName);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to register donation: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        User user = sessionService.getUser(token);
        List<DonationRecord> history = donorService.getDonationHistory(user.getId());
        return ResponseEntity.ok(history);
    }
}
