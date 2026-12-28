package com.fmi.cooking.recipes.web;

import com.fmi.cooking.recipes.dto.PaginatedResponse;
import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.service.RecipeService;
import com.fmi.cooking.recipes.util.PaginationUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    private final PaginationUtil paginationUtil;

    @Autowired
    public RecipeController(RecipeService recipeService, PaginationUtil paginationUtil) {
        this.recipeService = recipeService;
        this.paginationUtil = paginationUtil;
    }

    @GetMapping
    public ResponseEntity<PaginatedResponse<RecipeResponse>> getRecipes(@PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(paginationUtil.buildPaginatedResponse(recipeService.getRecipes(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeResponse> getRecipeById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(recipeService.getRecipeById(id));
    }

    @PostMapping
    public ResponseEntity<RecipeResponse> createRecipe(@Valid @RequestBody RecipeRequest recipeRequest) {
        RecipeResponse recipeResponse = recipeService.createRecipe(recipeRequest);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().pathSegment("{id}").buildAndExpand(recipeResponse.id()).toUri()).body(recipeResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecipeResponse> updateRecipe(@PathVariable("id") Long id, @Valid @RequestBody RecipeRequest recipeRequest) {
        return ResponseEntity.ok().body(recipeService.updateRecipe(id, recipeRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable("id") Long id) {
        recipeService.deleteRecipe(id);
        return ResponseEntity.noContent().build();
    }
}
