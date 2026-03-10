package com.example.demo.repository;

import com.example.demo.entity.UserSavedRecipe;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserSavedRecipeRepository extends JpaRepository<UserSavedRecipe, Integer> {
    List<UserSavedRecipe> findByUserId(Integer userId);
    Optional<UserSavedRecipe> findByUserIdAndRecipeId(Integer userId, Integer recipeId);
    boolean existsByUserIdAndRecipeId(Integer userId, Integer recipeId);
    void deleteByUserIdAndRecipeId(Integer userId, Integer recipeId);
}
