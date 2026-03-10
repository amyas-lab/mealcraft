package com.example.demo.service;

import com.example.demo.dto.UserProfileDto;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CuisineRepository cuisineRepository;
    private final DietTypeRepository dietTypeRepository;
    private final AllergyRepository allergyRepository;
    private final BudgetTierRepository budgetTierRepository;

    public UserProfileDto getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toDto(user);
    }

    @Transactional
    public void updateCuisinePreferences(String email, List<Integer> cuisineIds) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getCuisinePreferences().clear();
        cuisineIds.forEach(id -> {
            Cuisine cuisine = cuisineRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Cuisine not found: " + id));
            user.getCuisinePreferences().add(
                UserCuisine.builder().user(user).cuisine(cuisine).build()
            );
        });
        userRepository.save(user);
    }

    @Transactional
    public void updateDietPreferences(String email, List<Integer> dietIds) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getDietPreferences().clear();
        dietIds.forEach(id -> {
            DietType dt = dietTypeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("DietType not found: " + id));
            user.getDietPreferences().add(
                UserDiet.builder().user(user).dietType(dt).build()
            );
        });
        userRepository.save(user);
    }

    @Transactional
    public void updateAllergies(String email, List<Integer> allergyIds) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getAllergies().clear();
        allergyIds.forEach(id -> {
            Allergy allergy = allergyRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Allergy not found: " + id));
            user.getAllergies().add(
                UserAllergy.builder().user(user).allergy(allergy).build()
            );
        });
        userRepository.save(user);
    }

    @Transactional
    public void updateBudgetTier(String email, String budgetCode) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        BudgetTier tier = budgetTierRepository.findByCode(budgetCode)
                .orElseThrow(() -> new RuntimeException("BudgetTier not found: " + budgetCode));
        user.setBudgetTier(tier);
        userRepository.save(user);
    }

    private UserProfileDto toDto(User u) {
        return new UserProfileDto(
            u.getId(),
            u.getEmail(),
            u.getDisplayName(),
            u.getAvatarUrl(),
            u.getBudgetTier() != null ? u.getBudgetTier().getCode() : null,
            u.getCuisinePreferences().stream()
                .map(uc -> uc.getCuisine().getName()).toList(),
            u.getDietPreferences().stream()
                .map(ud -> ud.getDietType().getName()).toList(),
            u.getAllergies().stream()
                .map(ua -> ua.getAllergy().getName()).toList()
        );
    }
}
