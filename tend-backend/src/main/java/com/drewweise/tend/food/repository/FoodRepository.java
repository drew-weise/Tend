package com.drewweise.tend.food.repository;

import com.drewweise.tend.food.model.Food;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Integer> {

    List<Food> findByUser_UserId(Integer userId);
}