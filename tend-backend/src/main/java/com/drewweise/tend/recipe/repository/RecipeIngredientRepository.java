
package com.drewweise.tend.recipe.repository;

import com.drewweise.tend.recipe.model.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Handles database operations for RecipeFood entities.
 *
 * JpaRepository provides common operations automatically:
 * - save()
 * - findById()
 * - findAll()
 * - delete()
 *
 * Custom query methods allow us to retrieve ingredients
 * belonging to a specific Food.
 */
public interface RecipeIngredientRepository
        extends JpaRepository<RecipeIngredient, Integer> {

    /**
     * Retrieves all ingredients belonging to a Food.
     *
     * Spring Data JPA interprets the method name:
     *
     * findBy        -> Search for matching records
     * ParentFood    -> Follow the parentFood relationship
     * FoodId        -> Match the Food's foodId property
     *
     * Example:
     * findByParentFood_FoodId(5)
     *
     * Returns all RecipeFood records where
     * parentFood.foodId == 5.
     *
     * No SQL query needs to be written manually.
     */
    List<RecipeIngredient> findByParentFood_FoodId(Integer foodId);
}
