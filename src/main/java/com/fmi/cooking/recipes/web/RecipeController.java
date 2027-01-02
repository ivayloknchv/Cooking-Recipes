package com.fmi.cooking.recipes.web;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.fmi.cooking.recipes.dto.PaginatedResponse;
import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.service.RecipeService;
import com.fmi.cooking.recipes.util.PaginationUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

  private final RecipeService recipeService;

  private final PaginationUtil paginationUtil;

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("isAuthenticated()")
  public ResponseEntity<PaginatedResponse<RecipeResponse>> getRecipes(@PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
    return ResponseEntity.ok(paginationUtil.buildPaginatedResponse(recipeService.getRecipes(pageable)));
  }

  @GetMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("isAuthenticated()")
  public ResponseEntity<RecipeResponse> getRecipeById(@PathVariable("id") Long id) {
    return ResponseEntity.ok(recipeService.getRecipeById(id));
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("@recipeSecurityService.canCreateRecipe()")
  public ResponseEntity<RecipeResponse> createRecipe(@Valid @RequestBody RecipeRequest recipeRequest) {
    RecipeResponse recipeResponse = recipeService.createRecipe(recipeRequest);
    return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().pathSegment("{id}").buildAndExpand(recipeResponse.id()).toUri()).body(recipeResponse);
  }

  @PutMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("@recipeSecurityService.canEditRecipe(#id)")
  public ResponseEntity<RecipeResponse> updateRecipe(@PathVariable("id") Long id, @Valid @RequestBody RecipeRequest recipeRequest) {
    return ResponseEntity.ok().body(recipeService.updateRecipe(id, recipeRequest));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("@recipeSecurityService.canEditRecipe(#id)")
  public ResponseEntity<Void> deleteRecipe(@PathVariable("id") Long id) {
    recipeService.deleteRecipe(id);
    return ResponseEntity.noContent().build();
  }
}
