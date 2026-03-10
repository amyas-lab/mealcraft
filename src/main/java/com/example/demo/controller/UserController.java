package com.example.demo.controller;

import com.example.demo.dto.UserProfileDto;
import com.example.demo.repository.*;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final CuisineRepository cuisineRepository;
    private final DietTypeRepository dietTypeRepository;
    private final AllergyRepository allergyRepository;
    private final BudgetTierRepository budgetTierRepository;

    /** GET /api/users/me */
    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getProfile(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(userService.getProfile(user.getUsername()));
    }

    /** PUT /api/users/me/cuisines  body: [1, 3, 5] */
    @PutMapping("/me/cuisines")
    public ResponseEntity<Void> updateCuisines(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody List<Integer> cuisineIds) {
        userService.updateCuisinePreferences(user.getUsername(), cuisineIds);
        return ResponseEntity.noContent().build();
    }

    /** PUT /api/users/me/diets  body: [2, 4] */
    @PutMapping("/me/diets")
    public ResponseEntity<Void> updateDiets(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody List<Integer> dietIds) {
        userService.updateDietPreferences(user.getUsername(), dietIds);
        return ResponseEntity.noContent().build();
    }

    /** PUT /api/users/me/allergies  body: [1] */
    @PutMapping("/me/allergies")
    public ResponseEntity<Void> updateAllergies(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody List<Integer> allergyIds) {
        userService.updateAllergies(user.getUsername(), allergyIds);
        return ResponseEntity.noContent().build();
    }

    /** PUT /api/users/me/budget  body: {"code":"under_50k"} */
    @PutMapping("/me/budget")
    public ResponseEntity<Void> updateBudget(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody Map<String, String> body) {
        userService.updateBudgetTier(user.getUsername(), body.get("code"));
        return ResponseEntity.noContent().build();
    }

    // Lookup endpoints (for populating dropdowns in the mobile app)
    @GetMapping("/lookup/cuisines")
    public ResponseEntity<?> listCuisines() {
        return ResponseEntity.ok(cuisineRepository.findAll());
    }

    @GetMapping("/lookup/diets")
    public ResponseEntity<?> listDiets() {
        return ResponseEntity.ok(dietTypeRepository.findAll());
    }

    @GetMapping("/lookup/allergies")
    public ResponseEntity<?> listAllergies() {
        return ResponseEntity.ok(allergyRepository.findAll());
    }

    @GetMapping("/lookup/budget-tiers")
    public ResponseEntity<?> listBudgetTiers() {
        return ResponseEntity.ok(budgetTierRepository.findAll());
    }
}
