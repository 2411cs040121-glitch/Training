package com.bloodbank;

import com.bloodbank.dto.RegistrationRequest;
import com.bloodbank.model.User;
import com.bloodbank.repository.UserRepository;
import com.bloodbank.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@SpringBootTest
class BloodBankApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void testUserRegistrationAndAuth() {
        RegistrationRequest req = new RegistrationRequest();
        req.setEmail("test_donor@bloodbank.com");
        req.setPassword("password123");
        req.setRole("DONOR");
        req.setName("Test Donor");
        req.setPhone("1234567890");
        req.setLocation("New York");
        req.setBloodGroup("O+");
        req.setAge(25);
        req.setGender("Male");

        User registered = userService.registerUser(req);
        Assertions.assertNotNull(registered);
        Assertions.assertEquals("test_donor@bloodbank.com", registered.getEmail());

        // Test login
        Optional<User> authenticated = userService.authenticateUser("test_donor@bloodbank.com", "password123");
        Assertions.assertTrue(authenticated.isPresent());
        Assertions.assertEquals("Test Donor", authenticated.get().getName());

        // Test login failure
        Optional<User> wrongAuth = userService.authenticateUser("test_donor@bloodbank.com", "wrong_password");
        Assertions.assertTrue(wrongAuth.isEmpty());
    }
}
