package com.fmi.cooking.recipes.util.security;

import org.springframework.stereotype.Service;

import com.fmi.cooking.recipes.dao.RecipeRepository;
import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.util.AuthUtil;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecipeSecurityService {

  private final AuthUtil authUtil;

  private final RecipeRepository recipeRepository;

  public boolean canCreateRecipe() {
    User loggedUser = authUtil.getLoggedUser();
    if (loggedUser == null) {
      return false;
    }

    return loggedUser.getValidity() == UserValidity.ACTIVE;
  }

  public boolean canEditRecipe(Long recipeId) {
    User loggedUser = authUtil.getLoggedUser();
    if (loggedUser == null || loggedUser.getValidity() != UserValidity.ACTIVE) {
      return false;
    }

    Recipe recipe = recipeRepository.findById(recipeId)
        .orElseThrow(() -> new EntityNotFoundException(String.format(Constants.RECIPE_NOT_FOUND, recipeId)));

    return loggedUser.getRole() == UserRole.ADMIN || recipe.getAuthor().getId().equals(loggedUser.getId());
  }
}
