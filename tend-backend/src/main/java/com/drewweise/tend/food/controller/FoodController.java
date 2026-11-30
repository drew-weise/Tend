package com.drewweise.tend.food.controller;

import com.drewweise.tend.usda.dto.UsdaFoodSearchResult;
import com.drewweise.tend.usda.repository.UsdaFoodRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodController {
    private final UsdaFoodRepository usdaFoodRepository;

    public FoodController(UsdaFoodRepository usdaFoodRepository) {
        this.usdaFoodRepository = usdaFoodRepository;
    }

    @GetMapping("/ingredients/search")
    public List<UsdaFoodSearchResult> searchIngredients(@RequestParam String q) {
        return usdaFoodRepository.search(q);
    }
}
