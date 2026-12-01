package com.drewweise.tend.recipe.repository;

import com.drewweise.tend.recipe.model.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeIngredientRepository
        extends JpaRepository<RecipeIngredient, Integer> {
}