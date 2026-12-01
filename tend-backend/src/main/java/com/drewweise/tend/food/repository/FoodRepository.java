package com.drewweise.tend.food.repository;

import com.drewweise.tend.food.model.Food;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRepository
        extends JpaRepository<Food, Integer> {
}