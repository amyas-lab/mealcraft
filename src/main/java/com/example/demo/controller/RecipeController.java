package com.example.demo.controller;

import com.example.demo.dto.RecipeDto;
import com.example.demo.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;
    private final com.example.demo.service.RecipeScraperService recipeScraperService;

    @PostMapping("/scrape")
    public ResponseEntity<RecipeDto> scrape(@RequestParam String url, @RequestParam String cuisineType) {
        com.example.demo.entity.Recipe recipe = recipeScraperService.scrapeAndSave(url, cuisineType);
        return ResponseEntity.ok(new RecipeDto(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getIngredients(),
                recipe.getInstructions(),
                recipe.getSourceUrl(),
                recipe.getCuisineType(),
                recipe.getCreatedAt()
        ));
    }


    /** GET /api/recipes/search?keyword=chicken&cuisineType=Vietnamese */
    @GetMapping("/search")
    public ResponseEntity<List<RecipeDto>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String cuisineType) {
        return ResponseEntity.ok(recipeService.search(keyword, cuisineType));
    }

    /** GET /api/recipes/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<RecipeDto> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(recipeService.getById(id));
    }

    /** GET /api/recipes/saved — my bookmarks */
    @GetMapping("/saved")
    public ResponseEntity<List<RecipeDto>> getSaved(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(recipeService.getSavedRecipes(user.getUsername()));
    }

    /** POST /api/recipes/{id}/save */
    @PostMapping("/{id}/save")
    public ResponseEntity<Void> save(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Integer id) {
        recipeService.saveRecipe(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    /** DELETE /api/recipes/{id}/save */
    @DeleteMapping("/{id}/save")
    public ResponseEntity<Void> unsave(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Integer id) {
        recipeService.unsaveRecipe(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
