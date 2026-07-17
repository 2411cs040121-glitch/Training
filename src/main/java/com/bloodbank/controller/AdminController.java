package com.bloodbank.controller;

import com.bloodbank.model.*;
import com.bloodbank.service.AdminService;
import com.bloodbank.service.InventoryService;
import com.bloodbank.service.SessionService;
import com.bloodbank.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private SessionService sessionService;

    private ResponseEntity<?> checkAuth(String token) {
        User user = sessionService.getUser(token);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired or invalid");
        }
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied. Admins only.");
        }
        return null;
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getAllRequests(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        List<BloodRequest> requests = adminService.getAllRequests();
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/requests/{id}")
    public ResponseEntity<?> updateRequestStatus(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        try {
            String status = (String) body.get("status");
            String remarks = (String) body.get("remarks");
            if (status == null) {
                return ResponseEntity.badRequest().body("Status parameter is required");
            }

            BloodRequest request = adminService.updateRequestStatus(id, status, remarks);
            return ResponseEntity.ok(request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update request: " + e.getMessage());
        }
    }

    @GetMapping("/donations")
    public ResponseEntity<?> getAllDonations(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        List<DonationRecord> donations = adminService.getAllDonations();
        return ResponseEntity.ok(donations);
    }

    @PutMapping("/donations/{id}")
    public ResponseEntity<?> updateDonationStatus(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        try {
            String status = (String) body.get("status");
            if (status == null) {
                return ResponseEntity.badRequest().body("Status parameter is required");
            }

            DonationRecord donation = adminService.updateDonationStatus(id, status);
            return ResponseEntity.ok(donation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update donation: " + e.getMessage());
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        List<User> users = userService.findAllUsers();
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("User deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete user: " + e.getMessage());
        }
    }

    @GetMapping("/inventory")
    public ResponseEntity<?> getInventory(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        List<BloodInventory> inventory = inventoryService.getAllInventory();
        return ResponseEntity.ok(inventory);
    }

    @PutMapping("/inventory/update")
    public ResponseEntity<?> updateInventoryDirect(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Map<String, Object> body) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        try {
            String bloodGroup = (String) body.get("bloodGroup");
            Integer units = Integer.parseInt(body.get("units").toString());

            if (bloodGroup == null || units == null) {
                return ResponseEntity.badRequest().body("bloodGroup and units are required");
            }

            if (units >= 0) {
                inventoryService.addUnits(bloodGroup, units);
            } else {
                boolean success = inventoryService.deductUnits(bloodGroup, Math.abs(units));
                if (!success) {
                    return ResponseEntity.badRequest().body("Failed to deduct units: Insufficient stock");
                }
            }

            return ResponseEntity.ok(inventoryService.getAllInventory());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to update inventory: " + e.getMessage());
        }
    }

    @GetMapping("/reports")
    public ResponseEntity<?> getReports(@RequestHeader(value = "Authorization", required = false) String token) {
        ResponseEntity<?> authCheck = checkAuth(token);
        if (authCheck != null) return authCheck;

        return ResponseEntity.ok(adminService.getReports());
    }
}
