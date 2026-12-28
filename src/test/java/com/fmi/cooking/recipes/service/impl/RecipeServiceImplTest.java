package com.fmi.cooking.recipes.service.impl;

import com.fmi.cooking.recipes.dao.RecipeRepository;
import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidArgumentException;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.mapping.RecipeMapper;
import com.fmi.cooking.recipes.util.AuthUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceImplTest {

    @Mock
    private RecipeRepository recipeRepositoryMock;

    @Mock
    private RecipeMapper recipeMapperMock;

    @Mock
    private AuthUtil authUtilMock;

    @Mock
    private Pageable pageableMock;

    @Mock
    private Page<Recipe> recipePageMock;

    @Mock
    private Page<RecipeResponse> recipeResponsePageMock;

    @InjectMocks
    private RecipeServiceImpl recipeService;

    private static Recipe recipeStub;

    private static RecipeResponse recipeResponseStub;

    private static RecipeRequest recipeRequestStub;

    @BeforeAll
    static void setUp() {
        recipeStub = Recipe.builder().id(1L).author(User.builder().displayName("Jane Doe").username("jane-doe").build())
                .name("Pizza Recipe").shortDescription("This is a recipe for pizza.").preparationTimeMinutes(60)
                .products(List.of("Dough", "Tomato sauce", "Mozzarella")).recipeResultPictureURL("https://example.com/pizza.png")
                .longDescription("Prepare the dough, add toppings, and bake.").tags(List.of("Italian", "Vegetarian"))
                .createdAt(LocalDateTime.of(2026, 12, 1, 12, 30))
                .modifiedAt(LocalDateTime.of(2026, 12, 20, 10, 30))
                .build();

        recipeResponseStub = new RecipeResponse(1L, "Jane Doe", "jane-doe", "Pizza Recipe",
                "This is a recipe for pizza.", 60, List.of("Dough", "Tomato sauce", "Mozzarella"),
                "https://example.com/pizza.png", "Prepare the dough, add toppings, and bake.", List.of("Italian", "Vegetarian"),
                LocalDateTime.of(2026, 12, 1, 12, 30), LocalDateTime.of(2026, 12, 20, 10, 30));

        recipeRequestStub = new RecipeRequest("Pizza Recipe", "This is a recipe for pizza.", 60,
                List.of("Dough", "Tomato sauce", "Mozzarella"), "https://example.com/pizza.png",
                "Prepare the dough, add toppings, and bake.", List.of("Italian", "Vegetarian"));
    }

    @Test
    void testGetRecipes() {
        when(recipeRepositoryMock.findAll(pageableMock)).thenReturn(recipePageMock);
        when(recipePageMock.<RecipeResponse>map(any())).thenReturn(recipeResponsePageMock);

        Page<RecipeResponse> recipeResponsePage = recipeService.getRecipes(pageableMock);

        assertNotNull(recipeResponsePage, "Returned page response should not be null");
    }

    @Test
    void testGetRecipeById_nullId() {
        assertThrows(InvalidArgumentException.class, () -> recipeService.getRecipeById(null), "Should throw an exception when the id is null.");
    }

    @Test
    void testGetRecipeById_recipeNotFound() {
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> recipeService.getRecipeById(100L), "Should throw an exception when a recipe with Id 100 doesn't exist.");
    }

    @Test
    void testGetRecipeById() {
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.of(recipeStub));
        when(recipeMapperMock.toDTO(any(Recipe.class))).thenReturn(recipeResponseStub);

        RecipeResponse recipeResponse = recipeService.getRecipeById(1L);

        assertNotNull(recipeResponse, "Recipe response should not be null");
        assertSame(recipeResponseStub, recipeResponse, "Recipe response should be the same as the stubbed one.");
    }

    @Test
    void testCreateRecipe_nullRequest() {
        assertThrows(InvalidArgumentException.class, () -> recipeService.createRecipe(null), "Should throw an exception when the recipe request is null.");
    }

    @Test
    void testCreateRecipe_noPermissions() {
        when(authUtilMock.canCreateRecipes()).thenReturn(false);
        assertThrows(InvalidEntityActionException.class, () -> recipeService.createRecipe(recipeRequestStub), "Should throw an exception when the user doesn't have permissions to create recipes.");

    }

    @Test
    void testCreateRecipe() {
        when(authUtilMock.canCreateRecipes()).thenReturn(true);
        when(recipeMapperMock.toEntity(any(RecipeRequest.class))).thenReturn(recipeStub);
        when(recipeRepositoryMock.save(any(Recipe.class))).thenReturn(recipeStub);
        when(recipeMapperMock.toDTO(any(Recipe.class))).thenReturn(recipeResponseStub);

        RecipeResponse recipeResponse = recipeService.createRecipe(recipeRequestStub);

        assertNotNull(recipeResponse, "Recipe response should not be null");
        assertSame(recipeResponseStub, recipeResponse, "Recipe response should be the same as the stubbed one.");
    }

    @Test
    void testUpdateRecipe_nullId() {
        assertThrows(InvalidArgumentException.class, () -> recipeService.updateRecipe(null, recipeRequestStub), "Should throw an exception when the recipe Id is null.");
    }

    @Test
    void testUpdateRecipe_nullRequest() {
        assertThrows(InvalidArgumentException.class, () -> recipeService.updateRecipe(1L, null), "Should throw an exception when the recipe request is null.");
    }

    @Test
    void testUpdateRecipe_recipeNotFound() {
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> recipeService.updateRecipe(1L, recipeRequestStub), "Should throw an exception when the recipe cannot be found.");
    }

    @Test
    void testUpdateRecipe() {
        when(authUtilMock.canEditRecipes(any(Recipe.class))).thenReturn(true);
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.of(recipeStub));
        when(recipeMapperMock.updateEntity(any(RecipeRequest.class), any(Recipe.class))).thenReturn(recipeStub);
        when(recipeRepositoryMock.save(any(Recipe.class))).thenReturn(recipeStub);
        when(recipeMapperMock.toDTO(any(Recipe.class))).thenReturn(recipeResponseStub);

        RecipeResponse recipeResponse = recipeService.updateRecipe(1L, recipeRequestStub);

        assertNotNull(recipeResponse, "Recipe response should not be null");
        assertSame(recipeResponseStub, recipeResponse, "Recipe response should be the same as the stubbed one.");
    }

    @Test
    void testUpdateRecipe_noPermissions() {
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.of(recipeStub));
        when(authUtilMock.canEditRecipes(any(Recipe.class))).thenReturn(false);
        assertThrows(InvalidEntityActionException.class, () -> recipeService.updateRecipe(1L, recipeRequestStub), "Should throw an exception when the logged user doesn't have permissions to update the recipe.");
    }

    @Test
    void testDeleteRecipe_nullId() {
        assertThrows(InvalidArgumentException.class, () -> recipeService.deleteRecipe(null), "Should throw an exception when the recipe Id is null.");
    }

    @Test
    void testDeleteRecipe_recipeNotFound() {
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> recipeService.deleteRecipe(1L), "Should throw an exception when the recipe cannot be found.");
    }

    @Test
    void testDeleteRecipe_noPermissions() {
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.of(recipeStub));
        when(authUtilMock.canEditRecipes(any(Recipe.class))).thenReturn(false);
        assertThrows(InvalidEntityActionException.class, () -> recipeService.deleteRecipe(1L), "Should throw an exception when the logged user doesn't have permissions to update the recipe.");
    }

    @Test
    void testDeleteRecipe() {
        when(recipeRepositoryMock.findById(anyLong())).thenReturn(Optional.of(recipeStub));
        when(authUtilMock.canEditRecipes(any(Recipe.class))).thenReturn(true);

        recipeService.deleteRecipe(1L);
        verify(recipeRepositoryMock, times(1)).deleteById(anyLong());
    }

}
