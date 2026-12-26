package com.fmi.cooking.recipes.util;

import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUtilTest {

    @Mock
    private SecurityContext securityContextMock;

    @Mock
    private Authentication authenticationMock;

    @Mock
    private User userMock;

    @Mock
    private User anotherUserMock;

    @Mock
    private Recipe recipeMock;

    private MockedStatic<SecurityContextHolder> securityContextHolderMockedStatic;

    private AuthUtil authUtil;

    @BeforeEach
    void setUp() {
        authUtil = new AuthUtil();
        securityContextHolderMockedStatic = mockStatic(SecurityContextHolder.class);
    }

    @AfterEach
    void tearDown() {
        securityContextHolderMockedStatic.close();
    }

    @Test
    void testGetLoggedUser_nullAuthentication() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(null);

        assertNull(authUtil.getLoggedUser(), "Should be null when no authentication context is present.");
    }

    @Test
    void testGetLoggedUser_wrongPrincipalObject() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(null);

        assertNull(authUtil.getLoggedUser(), "Should be null when the principal object is null.");
    }

    @Test
    void testGetLoggedUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);

        User loggedUser = authUtil.getLoggedUser();

        assertNotNull(loggedUser, "Logged user should not be null.");
    }

    @Test
    void testCanCreateUser_noLoggedUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(null);

        assertTrue(authUtil.canCreateUsers(), "Should be true when no user is logged.");
    }

    @Test
    void testCanCreateUser_loggedUserNotAdmin() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getRole()).thenReturn(UserRole.USER);

        assertFalse(authUtil.canCreateUsers(), "Should be false when the logged user is not admin.");
    }

    @Test
    void testCanCreateUser_loggedAdminNotActive() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getRole()).thenReturn(UserRole.ADMIN);
        when(userMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

        assertFalse(authUtil.canCreateUsers(), "Should be false when the logged admin is suspended.");
    }

    @Test
    void testCanEditUsers_noLoggedUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(null);

        assertFalse(authUtil.canEditUsers(anotherUserMock), "Should be false when no user is logged.");
    }

    @Test
    void testCanEditUsers_notActiveValidityStatus() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getRole()).thenReturn(UserRole.ADMIN);
        when(userMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

        assertFalse(authUtil.canEditUsers(anotherUserMock), "Should be false when the user is suspended.");
    }

    @Test
    void testCanEditUsers_targetUserNotAdmin() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(null);

        assertFalse(authUtil.canEditUsers(anotherUserMock), "Should be false when no user is logged.");
    }

    @Test
    void testCanEditUsers_targetUserAnotherAdmin() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(anotherUserMock.getRole()).thenReturn(UserRole.ADMIN);
        when(userMock.getRole()).thenReturn(UserRole.ADMIN);
        when(anotherUserMock.getId()).thenReturn(1L);
        when(userMock.getId()).thenReturn(2L);

        assertFalse(authUtil.canEditUsers(anotherUserMock), "Should be false when trying to edit another admin.");
    }

    @Test
    void testCanEditUsers_adminEditsThemselves() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getRole()).thenReturn(UserRole.ADMIN);
        when(userMock.getId()).thenReturn(1L);

        assertTrue(authUtil.canEditUsers(userMock), "Should be true when an admin is trying to edit their own data.");
    }

    @Test
    void testCanEditUsers() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);

        assertFalse(authUtil.canEditUsers(anotherUserMock), "Should be false when no user is logged.");
    }

    @Test
    void testCanCreateEntities_noLoggedUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(null);

        assertFalse(authUtil.canCreateRecipes(), "Should be false when no user is logged.");
    }

    @Test
    void testCanCreateEntities_deactivatedUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.DEACTIVATED);

        assertFalse(authUtil.canCreateRecipes(), "Should be false when the user is deactivated.");
    }

    @Test
    void testCanCreateEntities_activeUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);

        assertTrue(authUtil.canCreateRecipes(), "Should be true when the user is active.");
    }

    @Test
    void testCanDeleteUsers_noLoggedUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(null);

        assertFalse(authUtil.canDeleteUsers(anotherUserMock), "Should be false when no user is logged.");
    }

    @Test
    void testCanDeleteUsers_notActiveValidityStatus() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

        assertFalse(authUtil.canDeleteUsers(anotherUserMock), "Should be false when the logged user is not active.");
    }

    @Test
    void testCanDeleteUsers_loggedUserNotAdmin() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getRole()).thenReturn(UserRole.USER);

        assertFalse(authUtil.canDeleteUsers(anotherUserMock), "Should be false when the logged user is not an admin.");
    }

    @Test
    void testCanDeleteUsers_targetUserIsAdmin() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getRole()).thenReturn(UserRole.ADMIN);
        when(anotherUserMock.getRole()).thenReturn(UserRole.ADMIN);

        assertFalse(authUtil.canDeleteUsers(anotherUserMock), "Should be false when the target user is also an admin.");
    }

    @Test
    void testCanDeleteUsers_adminDeletesRegularUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getRole()).thenReturn(UserRole.ADMIN);
        when(anotherUserMock.getRole()).thenReturn(UserRole.USER);

        assertTrue(authUtil.canDeleteUsers(anotherUserMock), "Should be true when an admin is deleting a regular user.");
    }

    @Test
    void testCanEditRecipes_noLoggedUser() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(null);

        assertFalse(authUtil.canEditRecipes(recipeMock), "Should be false when no user is logged.");
    }

    @Test
    void testCanEditRecipes_notActiveValidityStatus() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.SUSPENDED);

        assertFalse(authUtil.canEditRecipes(recipeMock), "Should be false when the logged user is suspended.");
    }

    @Test
    void testCanEditRecipes_loggedUserAdmin() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getRole()).thenReturn(UserRole.ADMIN);

        assertTrue(authUtil.canEditRecipes(recipeMock), "Should be true when the logged user is an admin.");
    }

    @Test
    void testCanEditRecipes_loggedUserNotAdminTryingToEditSomeoneElseRecipe() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getRole()).thenReturn(UserRole.USER);
        when(recipeMock.getAuthor()).thenReturn(anotherUserMock);
        when(userMock.getId()).thenReturn(1L);
        when(anotherUserMock.getId()).thenReturn(2L);

        assertFalse(authUtil.canEditRecipes(recipeMock), "Should be false when the logged user is trying to edit some else's recipe.");
    }

    @Test
    void testCanEditRecipes_loggedUserNotAdminEditingTheirOwnRecipe() {
        securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getPrincipal()).thenReturn(userMock);
        when(userMock.getValidity()).thenReturn(UserValidity.ACTIVE);
        when(userMock.getRole()).thenReturn(UserRole.USER);
        when(recipeMock.getAuthor()).thenReturn(userMock);
        when(userMock.getId()).thenReturn(1L);

        assertTrue(authUtil.canEditRecipes(recipeMock), "Should be true when the logged user is trying to edit their own recipe.");
    }
}