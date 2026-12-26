package com.fmi.cooking.recipes.mapping;

import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RecipeMapper {

    private final AuthUtil authUtil;

    @Autowired
    public RecipeMapper(AuthUtil authUtil) {
        this.authUtil = authUtil;
    }

    public RecipeResponse toDTO(Recipe recipe) {
        return new RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getAuthor().getDisplayName(),
                recipe.getAuthor().getUsername(),
                recipe.getShortDescription(),
                recipe.getPreparationTimeMinutes(),
                recipe.getProducts(),
                recipe.getRecipeResultPictureURL(),
                recipe.getLongDescription(),
                recipe.getTags(),
                recipe.getCreatedAt(),
                recipe.getModifiedAt()
        );
    }

    public Recipe toEntity(RecipeRequest recipeRequest) {
        return Recipe.builder()
                .author(authUtil.getLoggedUser())
                .name(recipeRequest.name())
                .shortDescription(recipeRequest.shortDescription())
                .preparationTimeMinutes(recipeRequest.preparationTimeMinutes())
                .products(recipeRequest.products())
                .recipeResultPictureURL(recipeRequest.recipeResultPictureURL())
                .longDescription(recipeRequest.longDescription())
                .tags(recipeRequest.tags())
                .build();
    }

    public Recipe updateEntity(RecipeRequest recipeRequest, Recipe recipe) {
        recipe.setName(recipeRequest.name());
        recipe.setShortDescription(recipeRequest.shortDescription());
        recipe.setPreparationTimeMinutes(recipeRequest.preparationTimeMinutes());
        recipe.setProducts(recipeRequest.products());
        recipe.setRecipeResultPictureURL(recipeRequest.recipeResultPictureURL());
        recipe.setLongDescription(recipeRequest.longDescription());
        recipe.setTags(recipeRequest.tags());

        return recipe;
    }
}
