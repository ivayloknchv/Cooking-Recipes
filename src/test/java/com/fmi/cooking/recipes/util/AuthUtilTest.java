package com.fmi.cooking.recipes.util;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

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

import com.fmi.cooking.recipes.entity.User;

@ExtendWith(MockitoExtension.class)
class AuthUtilTest {

  @Mock
  private SecurityContext securityContextMock;

  @Mock
  private Authentication authenticationMock;

  @Mock
  private User userMock;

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
}