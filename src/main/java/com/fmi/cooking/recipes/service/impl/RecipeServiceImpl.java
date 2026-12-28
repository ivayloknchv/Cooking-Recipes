package com.fmi.cooking.recipes.service.impl;

import com.fmi.cooking.recipes.dao.RecipeRepository;
import com.fmi.cooking.recipes.dto.RecipeRequest;
import com.fmi.cooking.recipes.dto.RecipeResponse;
import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidArgumentException;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.mapping.RecipeMapper;
import com.fmi.cooking.recipes.service.RecipeService;
import com.fmi.cooking.recipes.util.AuthUtil;
import com.fmi.cooking.recipes.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;

    private final RecipeMapper recipeMapper;

    private final AuthUtil authUtil;

    @Autowired
    public RecipeServiceImpl(RecipeRepository recipeRepository, RecipeMapper recipeMapper, AuthUtil authUtil) {
        this.recipeRepository = recipeRepository;
        this.recipeMapper = recipeMapper;
        this.authUtil = authUtil;
    }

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
    public RecipeResponse createRecipe(RecipeRequest recipeRequest) {
        if (recipeRequest == null) {
            throw new InvalidArgumentException(Constants.RECIPE_REQUEST_NULL);
        } else if (!authUtil.canCreateRecipes()) {
            throw new InvalidEntityActionException(Constants.CANNOT_CREATE_RECIPE);
        }

        Recipe recipe = recipeRepository.save(recipeMapper.toEntity(recipeRequest));
        return recipeMapper.toDTO(recipe);
    }

    @Override
    public RecipeResponse updateRecipe(Long id, RecipeRequest recipeRequest) {
        if (id == null) {
            throw new InvalidArgumentException(Constants.RECIPE_ID_NULL);
        } else if (recipeRequest == null) {
            throw new InvalidArgumentException(Constants.RECIPE_REQUEST_NULL);
        }

        Recipe recipe = recipeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.RECIPE_NOT_FOUND, id)));
        if (!authUtil.canEditRecipes(recipe)) {
            throw new InvalidEntityActionException(Constants.CANNOT_EDIT_RECIPE);
        }

        recipeRepository.save(recipeMapper.updateEntity(recipeRequest, recipe));
        return recipeMapper.toDTO(recipe);
    }

    @Override
    public void deleteRecipe(Long id) {
        if (id == null) {
            throw new InvalidArgumentException(Constants.RECIPE_ID_NULL);
        }

        Recipe recipe = recipeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.RECIPE_NOT_FOUND, id)));
        if (!authUtil.canEditRecipes(recipe)) {
            throw new InvalidEntityActionException(Constants.CANNOT_DELETE_RECIPE);
        }

        recipeRepository.deleteById(id);
    }
}
