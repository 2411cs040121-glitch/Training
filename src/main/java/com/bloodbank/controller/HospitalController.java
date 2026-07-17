package com.bloodbank.controller;

import com.bloodbank.model.BloodRequest;
import com.bloodbank.model.DonorProfile;
import com.bloodbank.model.User;
import com.bloodbank.service.DonorService;
import com.bloodbank.service.HospitalService;
import com.bloodbank.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hospital")
@CrossOrigin(origins = "*")
public class HospitalController {

    @Autowired
    private HospitalService hospitalService;

    @Autowired
    private DonorService donorService;

    @Autowired
    private SessionService sessionService;

    private ResponseEntity<?> checkAuth(String token) {
        User user = sessionService.getUser(token);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired or invalid");
        }
        if (!"HOSPITAL".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied. Hospitals only.");
        }
        return null;
    }

    @GetMapping("/donors")
    public ResponseEntity<?> searchDonors(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam String bloodGroup,
            @RequestParam(required = false) String location) {
        // We allow search for guest / login users. But let's check role if restricted.
        // Actually, the requirements say "Hospitals can search blood". Let's restrict it to HOSPITAL role.
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        if (bloodGroup == null || bloodGroup.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("bloodGroup parameter is required");
        }

        List<DonorProfile> donors = donorService.searchDonors(bloodGroup, location);
        return ResponseEntity.ok(donors);
    }

    @PostMapping("/request")
    public ResponseEntity<?> requestBlood(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Map<String, Object> body) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        User user = sessionService.getUser(token);
        try {
            String bloodGroup = (String) body.get("bloodGroup");
            Integer units = Integer.parseInt(body.get("units").toString());
            String urgency = (String) body.get("urgency");
            String remarks = (String) body.get("remarks");

            if (bloodGroup == null || units == null || urgency == null) {
                return ResponseEntity.badRequest().body("Required fields: bloodGroup, units, urgency");
            }

            BloodRequest request = hospitalService.requestBlood(user.getId(), bloodGroup, units, urgency, remarks);
            return ResponseEntity.ok(request);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to place blood request: " + e.getMessage());
        }
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getRequests(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        User user = sessionService.getUser(token);
        List<BloodRequest> requests = hospitalService.getRequestHistory(user.getId());
        return ResponseEntity.ok(requests);
    }
}
