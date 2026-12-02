package com.drewweise.tend.recipe.service;

import com.drewweise.tend.food.model.Food;
import com.drewweise.tend.food.repository.FoodRepository;
import com.drewweise.tend.recipe.dto.RecipeRequest;
import com.drewweise.tend.recipe.dto.RecipeResponse;
import com.drewweise.tend.recipe.model.RecipeIngredient;
import com.drewweise.tend.recipe.repository.RecipeIngredientRepository;
import com.drewweise.tend.usda.repository.UsdaFoodRepository;
import com.drewweise.tend.user.model.User;
import com.drewweise.tend.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RecipeService {

    private final FoodRepository foodRepository;
    private final RecipeIngredientRepository ingredientRepository;
    private final UserRepository userRepository;
    private final UsdaFoodRepository usdaFoodRepository;

    public RecipeService(
            FoodRepository foodRepository,
            RecipeIngredientRepository ingredientRepository,
            UserRepository userRepository,
            UsdaFoodRepository usdaFoodRepository
    ) {
        this.foodRepository = foodRepository;
        this.ingredientRepository = ingredientRepository;
        this.userRepository = userRepository;
        this.usdaFoodRepository = usdaFoodRepository;
    }

    public List<RecipeResponse> getRecipes(Integer userId) {
        return foodRepository.findByUser_UserId(userId)
                .stream()
                .map(food -> new RecipeResponse(
                        food.getFoodId(),
                        food.getName()
                ))
                .toList();
    }

    @Transactional
    public RecipeResponse createRecipe(Integer userId, RecipeRequest request) {

        if (request == null ||
                request.name() == null ||
                request.name().isBlank() ||
                request.servings() == null ||
                request.servings() < 1 ||
                request.ingredients() == null ||
                request.ingredients().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid recipe"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        Food recipe = new Food(request.name().trim(), user);

        recipe.setDescription(request.description());
        recipe.setYieldServings(BigDecimal.valueOf(request.servings()));

        if (request.instructions() != null) {
            recipe.setInstructions(String.join("\n", request.instructions()));
        }

        recipe = foodRepository.save(recipe);

        for (RecipeRequest.IngredientRequest ingredient : request.ingredients()) {

            if (ingredient == null ||
                    ingredient.usdaFdcId() == null ||
                    ingredient.usdaFdcId() <= 0 ||
                    ingredient.quantity() == null ||
                    ingredient.quantity().signum() <= 0 ||
                    ingredient.unit() == null ||
                    ingredient.unit().isBlank() ||
                    !usdaFoodRepository.existsByFdcId(ingredient.usdaFdcId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid ingredient"
                );
            }

            ingredientRepository.save(new RecipeIngredient(
                    recipe,
                    ingredient.usdaFdcId(),
                    ingredient.quantity(),
                    ingredient.unit().trim()
            ));
        }

        return new RecipeResponse(recipe.getFoodId(), recipe.getName());
    }
}