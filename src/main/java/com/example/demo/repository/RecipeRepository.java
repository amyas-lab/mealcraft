package com.example.demo.repository;

import com.example.demo.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Integer> {

    List<Recipe> findByCuisineTypeIgnoreCaseContaining(String cuisineType);

    @Query("""
        SELECT r FROM Recipe r
        WHERE (:keyword IS NULL
            OR LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(r.ingredients) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        AND (:cuisineType IS NULL
            OR LOWER(r.cuisineType) LIKE LOWER(CONCAT('%', :cuisineType, '%'))
        )
    """)
    List<Recipe> searchRecipes(@Param("keyword") String keyword,
                               @Param("cuisineType") String cuisineType);
}
