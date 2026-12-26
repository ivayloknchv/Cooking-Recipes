package com.fmi.cooking.recipes.mapping;

import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.util.AuthUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipeMapperTest {

    @Mock
    private AuthUtil authUtilMock;

    @InjectMocks
    private RecipeMapper recipeMapper;

    @Test
    void testToDTO() {
        Recipe recipeStub = Recipe.builder().id(1L).author(User.builder().displayName("Jane Doe").username("jane-doe").build())
                .name("Pizza Recipe").shortDescription("This is a recipe for pizza.").preparationTimeMinutes(60)
                .products(List.of("Dough", "Tomato sauce", "Mozzarella")).recipeResultPictureURL("https://example.com/pizza.png")
                .longDescription("Prepare the dough, add toppings, and bake.").tags(List.of("Italian", "Vegetarian"))
                .createdAt(LocalDateTime.of(2026, 12, 1, 12, 30))
                .modifiedAt(LocalDateTime.of(2026, 12, 20, 10, 30))
                .build();

        RecipeResponse recipeResponse = recipeMapper.toDTO(recipeStub);

        assertEquals(1L, recipeResponse.id(), "ID should be 1.");
        assertEquals("Pizza Recipe", recipeResponse.name(), "Name should be 'Pizza Recipe'.");
        assertEquals("Jane Doe", recipeResponse.authorDisplayName(), "Author display name should be 'Jane Doe'.");
        assertEquals("jane-doe", recipeResponse.authorUsername(), "Author username should be 'jane-doe'.");
        assertEquals("This is a recipe for pizza.", recipeResponse.shortDescription(), "Short description should match.");
        assertEquals(60, recipeResponse.preparationTimeMinutes(), "Preparation time should be 60 minutes.");
        assertEquals(List.of("Dough", "Tomato sauce", "Mozzarella"), recipeResponse.products(), "Products should match.");
        assertEquals("https://example.com/pizza.png", recipeResponse.recipeResultPictureURL(), "Result picture URL should match.");
        assertEquals("Prepare the dough, add toppings, and bake.", recipeResponse.longDescription(), "Long description should match.");
        assertEquals(List.of("Italian", "Vegetarian"), recipeResponse.tags(), "Tags should match.");
        assertEquals(LocalDateTime.of(2026, 12, 1, 12, 30), recipeResponse.createdAt(), "Creation time should match.");
        assertEquals(LocalDateTime.of(2026, 12, 20, 10, 30), recipeResponse.modifiedAt(), "Modification time should match.");
    }

    @Test
    void testToEntity() {
        RecipeRequest recipeRequestStub = new RecipeRequest("Pizza Recipe", "This is a recipe for pizza.", 60,
                List.of("Dough", "Tomato sauce", "Mozzarella"), "https://example.com/pizza.png",
                "Prepare the dough, add toppings, and bake.", List.of("Italian", "Vegetarian"));

        when(authUtilMock.getLoggedUser()).thenReturn(User.builder().displayName("Jane Doe").username("jane-doe").build());

        Recipe recipe = recipeMapper.toEntity(recipeRequestStub);

        assertEquals("jane-doe", recipe.getAuthor().getUsername(), "Author should be jane-doe");
        assertEquals("Pizza Recipe", recipe.getName(), "Name should be 'Pizza Recipe'.");
        assertEquals("This is a recipe for pizza.", recipe.getShortDescription(), "Short description should match.");
        assertEquals(60, recipe.getPreparationTimeMinutes(), "Preparation time should be 60 minutes.");
        assertEquals(List.of("Dough", "Tomato sauce", "Mozzarella"), recipe.getProducts(), "Products should match.");
        assertEquals("https://example.com/pizza.png", recipe.getRecipeResultPictureURL(), "Result picture URL should match.");
        assertEquals("Prepare the dough, add toppings, and bake.", recipe.getLongDescription(), "Long description should match.");
        assertEquals(List.of("Italian", "Vegetarian"), recipe.getTags(), "Tags should match.");
    }

    @Test
    void testUpdateEntity() {
        RecipeRequest recipeRequestStub = new RecipeRequest("Vegetarian Pizza Recipe", "This is a recipe for a vegetarian pizza.", 75,
                List.of("Dough", "Tomato sauce", "Mozzarella"), "https://example.com/pizza.png",
                "Prepare the dough, add toppings, and bake.", List.of("Italian", "Vegetarian"));

        Recipe recipeStub = Recipe.builder().id(1L).name("Pizza Recipe").shortDescription("This is a recipe for pizza.")
                .preparationTimeMinutes(60).products(List.of("Dough", "Tomato sauce", "Mozzarella")).recipeResultPictureURL("https://example.com/pizza.png")
                .longDescription("Prepare the dough, add toppings, and bake.").tags(List.of("Italian", "Vegetarian")).build();

        recipeMapper.updateEntity(recipeRequestStub, recipeStub);

        assertEquals("Vegetarian Pizza Recipe", recipeStub.getName(), "Name should be 'Vegetarian Pizza Recipe'.");
        assertEquals("This is a recipe for a vegetarian pizza.", recipeStub.getShortDescription(), "Short description should match.");
        assertEquals(75, recipeStub.getPreparationTimeMinutes(), "Preparation time should be 75 minutes.");
        assertEquals(List.of("Dough", "Tomato sauce", "Mozzarella"), recipeStub.getProducts(), "Products should match.");
        assertEquals("https://example.com/pizza.png", recipeStub.getRecipeResultPictureURL(), "Result picture URL should match.");
        assertEquals("Prepare the dough, add toppings, and bake.", recipeStub.getLongDescription(), "Long description should match.");
        assertEquals(List.of("Italian", "Vegetarian"), recipeStub.getTags(), "Tags should match.");
    }
}
