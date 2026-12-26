package com.fmi.cooking.recipes.web;

import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.service.RecipeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponents;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeControllerTest {

    @Mock
    private RecipeService recipeServiceMock;

    @Mock
    private RecipeResponse recipeResponseMock;

    @Mock
    private RecipeRequest recipeRequestMock;

    @Mock
    private ServletUriComponentsBuilder uriComponentsBuilderMock;

    @Mock
    private UriComponents uriComponentsMock;

    @InjectMocks
    private RecipeController recipeController;

    @Test
    void testGetAllRecipes() {
        when(recipeServiceMock.getAllRecipes()).thenReturn(List.of(recipeResponseMock));

        ResponseEntity<List<RecipeResponse>> recipeListResponseEntity = recipeController.getAllRecipes();

        verify(recipeServiceMock, times(1)).getAllRecipes();
        assertEquals(HttpStatus.OK, recipeListResponseEntity.getStatusCode(), "Status code should be 200.");
    }

    @Test
    void testGetRecipeById() {
        when(recipeServiceMock.getRecipeById(anyLong())).thenReturn(recipeResponseMock);

        ResponseEntity<RecipeResponse> recipeResponseEntity = recipeController.getRecipeById(1L);

        verify(recipeServiceMock, times(1)).getRecipeById(anyLong());
        assertEquals(HttpStatus.OK, recipeResponseEntity.getStatusCode(), "Status code should be 200.");
    }

    @Test
    void testCreateRecipe() {
        when(recipeServiceMock.createRecipe(any(RecipeRequest.class))).thenReturn(recipeResponseMock);

        try (MockedStatic<ServletUriComponentsBuilder> uriComponentsBuilderMockedStatic = mockStatic(ServletUriComponentsBuilder.class)) {
            uriComponentsBuilderMockedStatic.when(ServletUriComponentsBuilder::fromCurrentRequest).thenReturn(uriComponentsBuilderMock);
            when(uriComponentsBuilderMock.pathSegment(anyString())).thenReturn(uriComponentsBuilderMock);
            when(uriComponentsBuilderMock.buildAndExpand(anyLong())).thenReturn(uriComponentsMock);
            when(uriComponentsMock.toUri()).thenReturn(URI.create("https://localhost:8080/api/recipes/1"));

            ResponseEntity<RecipeResponse> recipeResponseEntity = recipeController.createRecipe(recipeRequestMock);

            verify(recipeServiceMock, times(1)).createRecipe(any(RecipeRequest.class));
            assertEquals(HttpStatus.CREATED, recipeResponseEntity.getStatusCode(), "Status code should be 201.");
        }
    }

    @Test
    void testUpdateRecipe() {
        ResponseEntity<RecipeResponse> recipeResponseEntity = recipeController.updateRecipe(1L, recipeRequestMock);

        verify(recipeServiceMock, times(1)).updateRecipe(anyLong(), any(RecipeRequest.class));
        assertEquals(HttpStatus.OK, recipeResponseEntity.getStatusCode(), "Status code should be 200.");
    }

    @Test
    void testDeleteRecipe() {
        ResponseEntity<Void> responseEntity = recipeController.deleteRecipe(1L);

        verify(recipeServiceMock, times(1)).deleteRecipe(anyLong());
        assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode(), "Status code should be 204.");
    }
}