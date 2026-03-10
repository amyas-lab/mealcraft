package com.example.demo.service;

import com.example.demo.entity.Recipe;
import com.example.demo.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecipeScraperService {

    private final RecipeRepository recipeRepository;

    /**
     * Basic Jsoup scraper for recipe pages.
     * Note: This is an illustrative implementation as every site has different CSS selectors.
     */
    public Recipe scrapeAndSave(String url, String cuisineType) {
        try {
            Document doc = Jsoup.connect(url).get();

            String title = doc.title();
            // Try to find structural elements (common patterns)
            String ingredients = doc.select(".ingredients, .recipe-ingredients").text();
            String instructions = doc.select(".instructions, .recipe-instructions, .steps").text();
            String description = doc.select("meta[name=description]").attr("content");

            if (ingredients.isBlank()) ingredients = "See source URL for ingredients.";
            if (instructions.isBlank()) instructions = "See source URL for instructions.";

            Recipe recipe = Recipe.builder()
                    .title(title)
                    .description(description)
                    .ingredients(ingredients)
                    .instructions(instructions)
                    .sourceUrl(url)
                    .cuisineType(cuisineType)
                    .build();

            return recipeRepository.save(recipe);
        } catch (Exception e) {
            throw new RuntimeException("Failed to scrape recipe: " + e.getMessage());
        }
    }
}
