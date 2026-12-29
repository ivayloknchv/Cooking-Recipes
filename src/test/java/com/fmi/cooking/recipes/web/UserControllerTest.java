package com.fmi.cooking.recipes.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponents;

import com.fmi.cooking.recipes.dto.PaginatedResponse;
import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.service.UserService;
import com.fmi.cooking.recipes.util.PaginationUtil;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

  @Mock
  private UserService userServiceMock;

  @Mock
  private PaginationUtil paginationUtilMock;

  @Mock
  private Page<UserResponse> pageUserResponseMock;

  @Mock
  private UserResponse userResponseMock;

  @Mock
  private Pageable pageableMock;

  @Mock
  private PaginatedResponse<UserResponse> paginatedUserResponseMock;

  @Mock
  private UserRequest userRequestMock;

  @Mock
  private ServletUriComponentsBuilder uriComponentsBuilderMock;

  @Mock
  private UriComponents uriComponentsMock;

  @InjectMocks
  private UserController userController;

  @Test
  void testGetUsers() {
    when(userServiceMock.getUsers(pageableMock)).thenReturn(pageUserResponseMock);
    when(paginationUtilMock.buildPaginatedResponse(pageUserResponseMock)).thenReturn(paginatedUserResponseMock);

    ResponseEntity<PaginatedResponse<UserResponse>> userListResponseEntity = userController.getUsers(pageableMock);

    verify(paginationUtilMock, times(1)).buildPaginatedResponse(pageUserResponseMock);
    verify(userServiceMock, times(1)).getUsers(pageableMock);
    assertEquals(HttpStatus.OK, userListResponseEntity.getStatusCode(), "Status code should be 200.");
  }

  @Test
  void testGetUserById() {
    when(userServiceMock.getUserById(anyLong())).thenReturn(userResponseMock);

    ResponseEntity<UserResponse> userResponseEntity = userController.getUserById(1L);

    verify(userServiceMock, times(1)).getUserById(anyLong());
    assertEquals(HttpStatus.OK, userResponseEntity.getStatusCode(), "Status code should be 200.");
  }

  @Test
  void testCreateUser() {
    when(userServiceMock.createUser(any(UserRequest.class))).thenReturn(userResponseMock);

    try (MockedStatic<ServletUriComponentsBuilder> uriComponentsBuilderMockedStatic = mockStatic(ServletUriComponentsBuilder.class)) {
      uriComponentsBuilderMockedStatic.when(ServletUriComponentsBuilder::fromCurrentRequest).thenReturn(uriComponentsBuilderMock);
      when(uriComponentsBuilderMock.pathSegment(anyString())).thenReturn(uriComponentsBuilderMock);
      when(uriComponentsBuilderMock.buildAndExpand(anyLong())).thenReturn(uriComponentsMock);
      when(uriComponentsMock.toUri()).thenReturn(URI.create("https://localhost:8080/api/users/1"));

      ResponseEntity<UserResponse> userResponseEntity = userController.createUser(userRequestMock);

      verify(userServiceMock, times(1)).createUser(any(UserRequest.class));
      assertEquals(HttpStatus.CREATED, userResponseEntity.getStatusCode(), "Status code should be 201.");
    }
  }

  @Test
  void testUpdateUser() {
    ResponseEntity<UserResponse> userResponseEntity = userController.updateUser(1L, userRequestMock);

    verify(userServiceMock, times(1)).updateUser(anyLong(), any(UserRequest.class));
    assertEquals(HttpStatus.OK, userResponseEntity.getStatusCode(), "Status code should be 200.");
  }

  @Test
  void testDeleteUser() {
    ResponseEntity<Void> responseEntity = userController.deleteUser(1L);

    verify(userServiceMock, times(1)).deleteUser(anyLong());
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode(), "Status code should be 204.");
  }
}