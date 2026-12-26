package com.fmi.cooking.recipes.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeResponse(
        Long id, String name, String authorDisplayName, String authorUsername, String shortDescription,
        int preparationTimeMinutes, List<String> products, String recipeResultPictureURL,
        String longDescription, List<String> tags, LocalDateTime createdAt, LocalDateTime modifiedAt) {
}
