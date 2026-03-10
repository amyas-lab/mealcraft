package com.example.demo.service;

import com.example.demo.dto.RecipeDto;
import com.example.demo.entity.Recipe;
import com.example.demo.entity.User;
import com.example.demo.entity.UserSavedRecipe;
import com.example.demo.repository.RecipeRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.UserSavedRecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final UserSavedRecipeRepository savedRecipeRepository;
    private final UserRepository userRepository;

    public List<RecipeDto> search(String keyword, String cuisineType) {
        return recipeRepository.searchRecipes(keyword, cuisineType).stream()
                .map(this::toDto)
                .toList();
    }

    public List<RecipeDto> getSavedRecipes(String email) {
        User user = findUser(email);
        return savedRecipeRepository.findByUserId(user.getId()).stream()
                .map(usr -> toDto(usr.getRecipe()))
                .toList();
    }

    @Transactional
    public void saveRecipe(String email, Integer recipeId) {
        User user = findUser(email);
        if (savedRecipeRepository.existsByUserIdAndRecipeId(user.getId(), recipeId)) {
            return; // already saved — idempotent
        }
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new RuntimeException("Recipe not found: " + recipeId));
        savedRecipeRepository.save(
            UserSavedRecipe.builder().user(user).recipe(recipe).build()
        );
    }

    @Transactional
    public void unsaveRecipe(String email, Integer recipeId) {
        User user = findUser(email);
        savedRecipeRepository.deleteByUserIdAndRecipeId(user.getId(), recipeId);
    }

    public RecipeDto getById(Integer id) {
        return toDto(recipeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipe not found")));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public RecipeDto toDto(Recipe r) {
        return new RecipeDto(r.getId(), r.getTitle(), r.getDescription(),
            r.getIngredients(), r.getInstructions(), r.getSourceUrl(),
            r.getCuisineType(), r.getCreatedAt());
    }
}
