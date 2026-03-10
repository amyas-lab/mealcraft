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
        System.out.println("[Scraper] Attempting to scrape: " + url);
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                    .timeout(10000)
                    .get();

            String title = doc.title();
            // Expanded selectors for better compatibility
            String ingredients = doc.select(".ingredients, .recipe-ingredients, [class*='ingredients'], #ingredients").text();
            String instructions = doc.select(".instructions, .recipe-instructions, .steps, [class*='instructions'], [class*='steps'], .preparation").text();
            String description = doc.select("meta[name=description]").attr("content");

            if (ingredients.isBlank()) {
                System.out.println("[Scraper] Warn: Could not find ingredients with common selectors.");
                ingredients = "Ingredients not found. Please visit source URL.";
            }
            if (instructions.isBlank()) {
                System.out.println("[Scraper] Warn: Could not find instructions with common selectors.");
                instructions = "Instructions not found. Please visit source URL.";
            }

            Recipe recipe = Recipe.builder()
                    .title(title)
                    .description(description)
                    .ingredients(ingredients)
                    .instructions(instructions)
                    .sourceUrl(url)
                    .cuisineType(cuisineType)
                    .build();

            Recipe saved = recipeRepository.save(recipe);
            System.out.println("[Scraper] Successfully saved recipe: " + saved.getTitle() + " (ID: " + saved.getId() + ")");
            return saved;
        } catch (Exception e) {
            System.err.println("[Scraper] Error scraping URL: " + url + " - " + e.getMessage());
            throw new RuntimeException("Failed to scrape recipe: " + e.getMessage());
        }
    }
}
