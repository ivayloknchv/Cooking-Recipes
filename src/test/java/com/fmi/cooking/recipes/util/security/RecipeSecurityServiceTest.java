package com.fmi.cooking.recipes.util.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fmi.cooking.recipes.dao.RecipeRepository;
import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.util.AuthUtil;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;

@ExtendWith(MockitoExtension.class)
class RecipeSecurityServiceTest {

  @Mock
  private AuthUtil authUtil;

  @Mock
  private RecipeRepository recipeRepository;

  @Mock
  private User loggedUserMock;

  @Mock
  private User anotherUserMock;

  @Mock
  private Recipe recipeMock;

  @InjectMocks
  private RecipeSecurityService recipeSecurityService;

  @Test
  void testCanCreateRecipe_noLoggedUser() {
    when(authUtil.getLoggedUser()).thenReturn(null);

    assertFalse(recipeSecurityService.canCreateRecipe(), "Should be false when no user is logged in.");
  }

  @Test
  void testCanCreateRecipe_deactivatedUser() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.DEACTIVATED);

    assertFalse(recipeSecurityService.canCreateRecipe(), "Should be false when the user is deactivated.");
  }

  @Test
  void testCanCreateRecipe_suspendedUser() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

    assertFalse(recipeSecurityService.canCreateRecipe(), "Should be false when the user is suspended.");
  }

  @Test
  void testCanCreateRecipe_activeUser() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);

    assertTrue(recipeSecurityService.canCreateRecipe(), "Should be true when the user is active.");
  }

  @Test
  void testCanEditRecipe_noLoggedUser() {
    when(authUtil.getLoggedUser()).thenReturn(null);

    assertFalse(recipeSecurityService.canEditRecipe(1L), "Should be false when no user is logged in.");
  }

  @Test
  void testCanEditRecipe_suspendedUser() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

    assertFalse(recipeSecurityService.canEditRecipe(1L), "Should be false when the user is suspended.");
  }

  @Test
  void testCanEditRecipe_deactivatedUser() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.DEACTIVATED);

    assertFalse(recipeSecurityService.canEditRecipe(1L), "Should be false when the user is deactivated.");
  }

  @Test
  void testCanEditRecipe_recipeNotFound() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(recipeRepository.findById(99L)).thenReturn(Optional.empty());

    Assertions.assertThrows(EntityNotFoundException.class, () -> recipeSecurityService.canEditRecipe(99L),
        "Should throw EntityNotFoundException when the recipe does not exist.");
  }

  @Test
  void testCanEditRecipe_activeAdmin() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipeMock));

    assertTrue(recipeSecurityService.canEditRecipe(1L), "Should be true when the logged user is an active admin.");
  }

  @Test
  void testCanEditRecipe_userEditsSomeoneElsesRecipe() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(loggedUserMock.getRole()).thenReturn(UserRole.USER);
    when(loggedUserMock.getId()).thenReturn(1L);
    when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipeMock));
    when(recipeMock.getAuthor()).thenReturn(anotherUserMock);
    when(anotherUserMock.getId()).thenReturn(2L);

    assertFalse(recipeSecurityService.canEditRecipe(1L), "Should be false when the user tries to edit someone else's recipe.");
  }

  @Test
  void testCanEditRecipe_userEditsOwnRecipe() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(loggedUserMock.getRole()).thenReturn(UserRole.USER);
    when(loggedUserMock.getId()).thenReturn(1L);
    when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipeMock));
    when(recipeMock.getAuthor()).thenReturn(anotherUserMock);
    when(anotherUserMock.getId()).thenReturn(1L);

    assertTrue(recipeSecurityService.canEditRecipe(1L), "Should be true when the user edits their own recipe.");
  }
}
