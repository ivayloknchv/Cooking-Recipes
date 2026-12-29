package com.fmi.cooking.recipes.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponents;

import com.fmi.cooking.recipes.config.jwt.JwtUtil;
import com.fmi.cooking.recipes.dto.LoginRequest;
import com.fmi.cooking.recipes.dto.LoginResponse;
import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.service.UserService;
import com.fmi.cooking.recipes.vo.UserRole;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

  @Mock
  private UserService userServiceMock;

  @Mock
  private AuthenticationManager authenticationManagerMock;

  @Mock
  private JwtUtil jwtUtilMock;

  @Mock
  private UserRequest userRequestMock;

  @Mock
  private UserResponse userResponseMock;

  @Mock
  private ServletUriComponentsBuilder uriComponentsBuilderMock;

  @Mock
  private UriComponents uriComponentsMock;

  @InjectMocks
  private AuthController authController;

  @Test
  void testRegister_registerAdmin() {
    when(userRequestMock.role()).thenReturn(UserRole.ADMIN);

    assertThrows(InvalidEntityActionException.class, () -> authController.register(userRequestMock), "Should throw an exception when trying to register an admin.");
    verify(userServiceMock, times(0)).createUser(any(UserRequest.class));
  }

  @Test
  void testRegister_registerUser() {
    when(userRequestMock.role()).thenReturn(UserRole.USER);
    when(userServiceMock.createUser(any(UserRequest.class))).thenReturn(userResponseMock);

    try (MockedStatic<ServletUriComponentsBuilder> uriComponentsBuilderMockedStatic = mockStatic(ServletUriComponentsBuilder.class)) {
      uriComponentsBuilderMockedStatic.when(ServletUriComponentsBuilder::fromCurrentContextPath).thenReturn(uriComponentsBuilderMock);
      when(uriComponentsBuilderMock.path(anyString())).thenReturn(uriComponentsBuilderMock);
      when(uriComponentsBuilderMock.buildAndExpand(anyLong())).thenReturn(uriComponentsMock);
      when(uriComponentsMock.toUri()).thenReturn(URI.create("https://localhost:8080/api/users/1"));

      ResponseEntity<UserResponse> userResponseEntity = authController.register(userRequestMock);

      verify(userServiceMock, times(1)).createUser(any(UserRequest.class));
      assertEquals(HttpStatus.CREATED, userResponseEntity.getStatusCode(), "Status code should be 201.");
    }
  }

  @Test
  void loginUser() {
    when(userServiceMock.getUserByUsername(anyString())).thenReturn(userResponseMock);
    when(jwtUtilMock.generateToken(anyString())).thenReturn("jwtToken");

    ResponseEntity<LoginResponse> loginResponseEntity = authController.login(new LoginRequest("user", "123456"));

    verify(authenticationManagerMock, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
    assertEquals(HttpStatus.OK, loginResponseEntity.getStatusCode(), "Status code should be 200.");
    assertEquals(new LoginResponse(userResponseMock, "jwtToken"), loginResponseEntity.getBody(), "Login response should match.");
  }
}