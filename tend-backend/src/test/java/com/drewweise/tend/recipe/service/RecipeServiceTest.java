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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecipeServiceTest {

    private FoodRepository foodRepository;
    private RecipeIngredientRepository ingredientRepository;
    private UserRepository userRepository;
    private UsdaFoodRepository usdaFoodRepository;

    private RecipeService recipeService;
    private User user;

    @BeforeEach
    void setUp() {
        foodRepository = mock(FoodRepository.class);
        ingredientRepository = mock(RecipeIngredientRepository.class);
        userRepository = mock(UserRepository.class);
        usdaFoodRepository = mock(UsdaFoodRepository.class);

        recipeService = new RecipeService(
                foodRepository,
                ingredientRepository,
                userRepository,
                usdaFoodRepository
        );

        user = new User("abc123");
    }

    @Test
    void returnsUserRecipes() {
        Food food = new Food("Orange Chicken", user);
        ReflectionTestUtils.setField(food, "foodId", 1);

        when(foodRepository.findByUser_UserId(1))
                .thenReturn(List.of(food));

        List<RecipeResponse> result = recipeService.getRecipes(1);

        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().foodId());
        assertEquals("Orange Chicken", result.getFirst().name());

        verify(foodRepository).findByUser_UserId(1);
    }

    @Test
    void createsValidRecipe() {
        RecipeRequest request = validRequest();

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(usdaFoodRepository.existsByFdcId(123L))
                .thenReturn(true);

        when(foodRepository.save(any(Food.class)))
                .thenAnswer(invocation -> {
                    Food food = invocation.getArgument(0);
                    ReflectionTestUtils.setField(food, "foodId", 1);
                    return food;
                });

        RecipeResponse result = recipeService.createRecipe(1, request);

        assertEquals(1, result.foodId());
        assertEquals("Orange Chicken", result.name());

        ArgumentCaptor<Food> foodCaptor =
                ArgumentCaptor.forClass(Food.class);

        verify(foodRepository).save(foodCaptor.capture());

        Food savedFood = foodCaptor.getValue();

        assertEquals("Orange Chicken", savedFood.getName());
        assertEquals("Chicken with rice", savedFood.getDescription());
        assertEquals(BigDecimal.valueOf(4), savedFood.getYieldServings());
        assertEquals("Cook chicken\nCook rice", savedFood.getInstructions());
        assertSame(user, savedFood.getUser());

        ArgumentCaptor<RecipeIngredient> ingredientCaptor =
                ArgumentCaptor.forClass(RecipeIngredient.class);

        verify(ingredientRepository).save(ingredientCaptor.capture());

        RecipeIngredient savedIngredient = ingredientCaptor.getValue();

        assertEquals(123L, savedIngredient.getUsdaFdcId());
        assertEquals(BigDecimal.valueOf(2), savedIngredient.getQuantity());
        assertEquals("cup", savedIngredient.getUnit());
        assertSame(savedFood, savedIngredient.getParentFood());
    }

    @Test
    void rejectsBlankRecipeName() {
        RecipeRequest request = new RecipeRequest(
                "",
                null,
                4,
                validRequest().ingredients(),
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> recipeService.createRecipe(1, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(foodRepository, ingredientRepository);
    }

    @Test
    void rejectsInvalidServingCount() {
        RecipeRequest request = new RecipeRequest(
                "Orange Chicken",
                null,
                0,
                validRequest().ingredients(),
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> recipeService.createRecipe(1, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(foodRepository, ingredientRepository);
    }

    @Test
    void rejectsMissingUser() {
        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> recipeService.createRecipe(1, validRequest())
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(foodRepository, ingredientRepository);
    }

    @Test
    void rejectsNonexistentUsdaFood() {
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(foodRepository.save(any(Food.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(usdaFoodRepository.existsByFdcId(123L))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> recipeService.createRecipe(1, validRequest())
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(ingredientRepository);
    }

    private RecipeRequest validRequest() {
        return new RecipeRequest(
                "Orange Chicken",
                "Chicken with rice",
                4,
                List.of(
                        new RecipeRequest.IngredientRequest(
                                123L,
                                BigDecimal.valueOf(2),
                                "cup"
                        )
                ),
                List.of("Cook chicken", "Cook rice")
        );
    }
}