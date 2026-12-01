package com.drewweise.tend.recipe.model;

import com.drewweise.tend.food.model.Food;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;

@Entity
@Getter
@Table(name = "food_ingredients")
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "food_ingredient_id")
    private Integer recipeFoodId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_food_id", nullable = false)
    private Food parentFood;

    @Column(name = "usda_fdc_id", nullable = false)
    private Long usdaFdcId;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(nullable = false)
    private String unit;

    protected RecipeIngredient() {}

    public RecipeIngredient(
            Food parentFood,
            Long usdaFdcId,
            BigDecimal quantity,
            String unit
    ) {
        this.parentFood = parentFood;
        this.usdaFdcId = usdaFdcId;
        this.quantity = quantity;
        this.unit = unit;
    }
}