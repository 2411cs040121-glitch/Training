package com.bloodbank.service;

import com.bloodbank.dto.RegistrationRequest;
import com.bloodbank.model.DonorProfile;
import com.bloodbank.model.HospitalProfile;
import com.bloodbank.model.User;
import com.bloodbank.repository.DonorProfileRepository;
import com.bloodbank.repository.HospitalProfileRepository;
import com.bloodbank.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DonorProfileRepository donorProfileRepository;

    @Autowired
    private HospitalProfileRepository hospitalProfileRepository;

    @PostConstruct
    public void initAdmin() {
        // Pre-create admin if not exists
        if (userRepository.findByEmail("admin@bloodbank.com").isEmpty()) {
            User admin = new User(
                "admin@bloodbank.com",
                hashPassword("admin123"),
                "ADMIN",
                "System Administrator",
                "1234567890",
                "System"
            );
            userRepository.save(admin);
        }
    }

    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    @Transactional
    public User registerUser(RegistrationRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        String hashedPassword = hashPassword(req.getPassword());
        User user = new User(
            req.getEmail(),
            hashedPassword,
            req.getRole().toUpperCase(),
            req.getName(),
            req.getPhone(),
            req.getLocation()
        );

        User savedUser = userRepository.save(user);

        if ("DONOR".equalsIgnoreCase(req.getRole())) {
            DonorProfile donorProfile = new DonorProfile(
                savedUser,
                req.getBloodGroup(),
                req.getAge(),
                req.getGender(),
                true, // Default available
                null  // No last donation date yet
            );
            donorProfileRepository.save(donorProfile);
        } else if ("HOSPITAL".equalsIgnoreCase(req.getRole())) {
            HospitalProfile hospitalProfile = new HospitalProfile(
                savedUser,
                req.getLicenseNumber()
            );
            hospitalProfileRepository.save(hospitalProfile);
        }

        return savedUser;
    }

    public Optional<User> authenticateUser(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getPassword().equals(hashPassword(password))) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public List<User> findByRole(String role) {
        return userRepository.findByRole(role.toUpperCase());
    }

    @Transactional
    public void deleteUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if ("DONOR".equalsIgnoreCase(user.getRole())) {
                donorProfileRepository.deleteById(id);
            } else if ("HOSPITAL".equalsIgnoreCase(user.getRole())) {
                hospitalProfileRepository.deleteById(id);
            }
            userRepository.deleteById(id);
        }
    }
}
