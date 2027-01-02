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

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.util.AuthUtil;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;

@ExtendWith(MockitoExtension.class)
class UserSecurityServiceTest {

  @Mock
  private AuthUtil authUtil;

  @Mock
  private UserRepository userRepository;

  @Mock
  private User loggedUserMock;

  @Mock
  private User targetUserMock;

  @InjectMocks
  private UserSecurityService userSecurityService;

  @Test
  void testCanCreateUser_noLoggedUser() {
    when(authUtil.getLoggedUser()).thenReturn(null);

    assertFalse(userSecurityService.canCreateUser(), "Should be false when no user is logged in.");
  }

  @Test
  void testCanCreateUser_loggedUserNotAdmin() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.USER);

    assertFalse(userSecurityService.canCreateUser(), "Should be false when the logged user is not an admin.");
  }

  @Test
  void testCanCreateUser_loggedAdminNotActive() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

    assertFalse(userSecurityService.canCreateUser(), "Should be false when the logged admin is suspended.");
  }

  @Test
  void testCanCreateUser_loggedAdminDeactivated() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.DEACTIVATED);

    assertFalse(userSecurityService.canCreateUser(), "Should be false when the logged admin is deactivated.");
  }

  @Test
  void testCanCreateUser_activeAdmin() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);

    assertTrue(userSecurityService.canCreateUser(), "Should be true when the logged user is an active admin.");
  }

  @Test
  void testCanEditUser_noLoggedUser() {
    when(authUtil.getLoggedUser()).thenReturn(null);

    assertFalse(userSecurityService.canEditUser(1L), "Should be false when no user is logged in.");
  }

  @Test
  void testCanEditUser_loggedUserNotAdmin() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.USER);

    assertFalse(userSecurityService.canEditUser(1L), "Should be false when the logged user is not an admin.");
  }

  @Test
  void testCanEditUser_loggedAdminNotActive() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

    assertFalse(userSecurityService.canEditUser(1L), "Should be false when the logged admin is suspended.");
  }

  @Test
  void testCanEditUser_targetUserNotFound() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    Assertions.assertThrows(EntityNotFoundException.class, () -> userSecurityService.canEditUser(99L),
        "Should throw EntityNotFoundException when target user does not exist.");
  }

  @Test
  void testCanEditUser_targetUserIsAnotherAdmin() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(loggedUserMock.getId()).thenReturn(1L);
    when(userRepository.findById(2L)).thenReturn(Optional.of(targetUserMock));
    when(targetUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(targetUserMock.getId()).thenReturn(2L);

    assertFalse(userSecurityService.canEditUser(2L), "Should be false when trying to edit another admin.");
  }

  @Test
  void testCanEditUser_adminEditsThemselves() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(loggedUserMock.getId()).thenReturn(1L);
    when(userRepository.findById(1L)).thenReturn(Optional.of(targetUserMock));
    when(targetUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(targetUserMock.getId()).thenReturn(1L);

    assertTrue(userSecurityService.canEditUser(1L), "Should be true when an admin edits themselves.");
  }

  @Test
  void testCanEditUser_adminEditsRegularUser() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(userRepository.findById(2L)).thenReturn(Optional.of(targetUserMock));
    when(targetUserMock.getRole()).thenReturn(UserRole.USER);

    assertTrue(userSecurityService.canEditUser(2L), "Should be true when an admin edits a regular user.");
  }

  @Test
  void testCanDeleteUser_noLoggedUser() {
    when(authUtil.getLoggedUser()).thenReturn(null);

    assertFalse(userSecurityService.canDeleteUser(1L), "Should be false when no user is logged in.");
  }

  @Test
  void testCanDeleteUser_loggedUserNotAdmin() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.USER);

    assertFalse(userSecurityService.canDeleteUser(1L), "Should be false when the logged user is not an admin.");
  }

  @Test
  void testCanDeleteUser_loggedAdminNotActive() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

    assertFalse(userSecurityService.canDeleteUser(1L), "Should be false when the logged admin is suspended.");
  }

  @Test
  void testCanDeleteUser_targetUserNotFound() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    Assertions.assertThrows(EntityNotFoundException.class, () -> userSecurityService.canDeleteUser(99L),
        "Should throw EntityNotFoundException when target user does not exist.");
  }

  @Test
  void testCanDeleteUser_targetUserIsAdmin() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(userRepository.findById(2L)).thenReturn(Optional.of(targetUserMock));
    when(targetUserMock.getRole()).thenReturn(UserRole.ADMIN);

    assertFalse(userSecurityService.canDeleteUser(2L), "Should be false when the target user is also an admin.");
  }

  @Test
  void testCanDeleteUser_adminDeletesRegularUser() {
    when(authUtil.getLoggedUser()).thenReturn(loggedUserMock);
    when(loggedUserMock.getRole()).thenReturn(UserRole.ADMIN);
    when(loggedUserMock.getValidity()).thenReturn(UserValidity.ACTIVE);
    when(userRepository.findById(2L)).thenReturn(Optional.of(targetUserMock));
    when(targetUserMock.getRole()).thenReturn(UserRole.USER);

    assertTrue(userSecurityService.canDeleteUser(2L), "Should be true when an admin deletes a regular user.");
  }
}
