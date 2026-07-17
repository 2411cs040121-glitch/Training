package com.bloodbank.service;

import com.bloodbank.model.BloodInventory;
import com.bloodbank.repository.BloodInventoryRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    private BloodInventoryRepository inventoryRepository;

    private static final List<String> BLOOD_GROUPS = Arrays.asList(
        "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"
    );

    @PostConstruct
    public void initInventory() {
        for (String group : BLOOD_GROUPS) {
            if (inventoryRepository.findByBloodGroup(group).isEmpty()) {
                inventoryRepository.save(new BloodInventory(group, 0));
            }
        }
    }

    public List<BloodInventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    @Transactional
    public void addUnits(String bloodGroup, Integer units) {
        Optional<BloodInventory> invOpt = inventoryRepository.findByBloodGroup(bloodGroup.toUpperCase());
        if (invOpt.isPresent()) {
            BloodInventory inv = invOpt.get();
            inv.setUnits(inv.getUnits() + units);
            inventoryRepository.save(inv);
        }
    }

    @Transactional
    public boolean deductUnits(String bloodGroup, Integer units) {
        Optional<BloodInventory> invOpt = inventoryRepository.findByBloodGroup(bloodGroup.toUpperCase());
        if (invOpt.isPresent()) {
            BloodInventory inv = invOpt.get();
            if (inv.getUnits() >= units) {
                inv.setUnits(inv.getUnits() - units);
                inventoryRepository.save(inv);
                return true;
            }
        }
        return false;
    }

    public boolean hasSufficientStock(String bloodGroup, Integer units) {
        Optional<BloodInventory> invOpt = inventoryRepository.findByBloodGroup(bloodGroup.toUpperCase());
        return invOpt.map(inv -> inv.getUnits() >= units).orElse(false);
    }
}
