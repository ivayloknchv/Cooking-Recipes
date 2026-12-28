package com.fmi.cooking.recipes.service;

import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RecipeService {
    Page<RecipeResponse> getRecipes(Pageable pageable);

    RecipeResponse getRecipeById(Long id);

    RecipeResponse createRecipe(RecipeRequest recipeRequest);

    RecipeResponse updateRecipe(Long id, RecipeRequest recipeRequest);

    void deleteRecipe(Long id);
}
