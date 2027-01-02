package com.fmi.cooking.recipes.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fmi.cooking.recipes.dao.RecipeRepository;
import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidArgumentException;
import com.fmi.cooking.recipes.mapping.RecipeMapper;
import com.fmi.cooking.recipes.service.RecipeService;
import com.fmi.cooking.recipes.util.Constants;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

  private final RecipeRepository recipeRepository;

  private final RecipeMapper recipeMapper;

  @Override
  public Page<RecipeResponse> getRecipes(Pageable pageable) {
    return recipeRepository.findAll(pageable).map(recipeMapper::toDTO);
  }

  @Override
  public RecipeResponse getRecipeById(Long id) {
    if (id == null) {
      throw new InvalidArgumentException(Constants.RECIPE_ID_NULL);
    }

    return recipeRepository.findById(id).map(recipeMapper::toDTO).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.RECIPE_NOT_FOUND, id)));
  }

  @Override
  @Transactional
  public RecipeResponse createRecipe(RecipeRequest recipeRequest) {
    if (recipeRequest == null) {
      throw new InvalidArgumentException(Constants.RECIPE_REQUEST_NULL);
    }

    Recipe recipe = recipeRepository.save(recipeMapper.toEntity(recipeRequest));
    return recipeMapper.toDTO(recipe);
  }

  @Override
  @Transactional
  public RecipeResponse updateRecipe(Long id, RecipeRequest recipeRequest) {
    if (id == null) {
      throw new InvalidArgumentException(Constants.RECIPE_ID_NULL);
    } else if (recipeRequest == null) {
      throw new InvalidArgumentException(Constants.RECIPE_REQUEST_NULL);
    }

    Recipe recipe = recipeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.RECIPE_NOT_FOUND, id)));
    recipe = recipeRepository.save(recipeMapper.updateEntity(recipeRequest, recipe));
    return recipeMapper.toDTO(recipe);
  }

  @Override
  @Transactional
  public void deleteRecipe(Long id) {
    if (id == null) {
      throw new InvalidArgumentException(Constants.RECIPE_ID_NULL);
    } else if (!recipeRepository.existsById(id)) {
      throw new EntityNotFoundException(String.format(Constants.RECIPE_NOT_FOUND, id));
    }

    recipeRepository.deleteById(id);
  }
}
