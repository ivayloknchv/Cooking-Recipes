package com.fmi.cooking.recipes.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RecipeRequest(
    @NotBlank(message = "Recipe name cannot be blank.") @Size(max = 80, message = "Recipe name cannot be longer than 80 symbols.") String name,
    @NotBlank(message = "Short description cannot be blank.") @Size(max = 256, message = "Short description cannot be longer than 256 symbols.") String shortDescription,
    @NotNull(message = "Preparation time cannot be null.") @Min(value = 1, message = "Preparation times must be a positive number.") Integer preparationTimeMinutes,
    @NotEmpty(message = "Products list cannot be empty.") List<@NotBlank(message = "Products cannot be blank.")String> products,
    @NotBlank(message = "Picture URL cannot be blank.") @Pattern(regexp = "^(data:([\\w+.-]+/[\\w+.-]+)?(;charset=[\\w-]+)?(;base64)?,[\\w!$&'()*+,;=\\-.~:@/?%\\s]+|https?://[^\\s/$.?#].\\S*)$", flags = Pattern.Flag.CASE_INSENSITIVE, message = "Result picture URL is not in valid format.") String recipeResultPictureURL,
    @NotBlank(message = "Long description cannot be blank.") @Size(max = 2048, message = "Long description cannot be longer than 2048 symbols.") String longDescription,
    @NotEmpty(message = "Tags list cannot be empty.") List<@NotBlank(message = "Tags cannot be blank.") String> tags) {
}
