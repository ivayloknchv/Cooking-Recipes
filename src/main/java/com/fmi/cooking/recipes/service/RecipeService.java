package com.fmi.cooking.recipes.service;

import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;

import java.util.List;

public interface RecipeService {
    List<RecipeResponse> getAllRecipes();

    RecipeResponse getRecipeById(Long id);

    RecipeResponse createRecipe(RecipeRequest recipeRequest);

    RecipeResponse updateRecipe(Long id, RecipeRequest recipeRequest);

    void deleteRecipe(Long id);
}
