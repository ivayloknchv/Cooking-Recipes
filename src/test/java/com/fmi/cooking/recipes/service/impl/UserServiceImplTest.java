package com.fmi.cooking.recipes.service.impl;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.DuplicateEntityException;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidArgumentException;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.mapping.UserMapper;
import com.fmi.cooking.recipes.util.AuthUtil;
import com.fmi.cooking.recipes.vo.Gender;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private UserMapper userMapperMock;

    @Mock
    private AuthUtil authUtilMock;

    @InjectMocks
    private UserServiceImpl userService;

    private static User adminStub;

    private static User userStub;

    private static UserResponse userResponseStub;

    private static UserRequest userRequestStub;

    @BeforeAll
    static void setUp() {
        adminStub = User.builder().id(1L).displayName("Admin User").username("admin")
                .gender(Gender.MALE).role(UserRole.ADMIN).profilePictureURL("https://example/admin.png")
                .validity(UserValidity.ACTIVE).registeredAt(LocalDateTime.of(2026, 12, 1, 12, 30))
                .modifiedAt(LocalDateTime.of(2026, 12, 20, 10, 30)).build();

        userStub = User.builder().id(1L).displayName("Jane Doe").username("jane_doe")
                .gender(Gender.FEMALE).role(UserRole.USER).profilePictureURL("https://example/janedoe.png")
                .validity(UserValidity.ACTIVE).registeredAt(LocalDateTime.of(2026, 12, 1, 12, 30))
                .modifiedAt(LocalDateTime.of(2026, 12, 20, 10, 30)).build();

        userResponseStub = new UserResponse(1L, "Jane Doe", "jane-doe", Gender.FEMALE,
                UserRole.USER, "https://example/janedoe.png", "My profile", UserValidity.ACTIVE,
                LocalDateTime.of(2026, 12, 1, 12, 30),
                LocalDateTime.of(2026, 12, 20, 10, 30));

        userRequestStub = new UserRequest("Jane Doe", "jane-doe", "123456", Gender.FEMALE,
                UserRole.USER, "https://example/janedoe.png", "My profile", UserValidity.ACTIVE);
    }

    @Test
    void testGetAllUsers() {
        when(userRepositoryMock.findAll()).thenReturn(List.of(userStub));
        when(userMapperMock.toDTO(any(User.class))).thenReturn(userResponseStub);

        List<UserResponse> userResponseList = userService.getAllUsers();

        assertNotNull(userResponseList, "Returned list should not be null");
        assertEquals(1, userResponseList.size(), "Only one user should be in the list.");
    }

    @Test
    void testGetUserById_nullId() {
        assertThrows(InvalidArgumentException.class, () -> userService.getUserById(null), "Should throw an exception when the id is null.");
    }

    @Test
    void testGetUserById_userNotFound() {
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> userService.getUserById(100L), "Should throw an exception when an user with Id 100 doesn't exist.");
    }

    @Test
    void testGetUserByIdById() {
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.of(userStub));
        when(userMapperMock.toDTO(any(User.class))).thenReturn(userResponseStub);

        UserResponse userResponse = userService.getUserById(1L);

        assertNotNull(userResponse, "User response should not be null");
        assertSame(userResponseStub, userResponse, "User response should be the same as the stubbed one.");
    }

    @Test
    void testGetUserByUsername_nullUsername() {
        assertThrows(InvalidArgumentException.class, () -> userService.getUserByUsername(null), "Should throw an exception when the username is null.");
    }

    @Test
    void testGetUserByUsername_blankUsername() {
        assertThrows(InvalidArgumentException.class, () -> userService.getUserByUsername("   "), "Should throw an exception when the username is blank.");
    }

    @Test
    void testGetUserByUsername_userNotFound() {
        when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> userService.getUserByUsername("user"), "Should throw an exception when an user with username 'user' doesn't exist.");
    }

    @Test
    void testGetUserByUsername() {
        when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.of(userStub));
        when(userMapperMock.toDTO(any(User.class))).thenReturn(userResponseStub);

        UserResponse userResponse = userService.getUserByUsername("jane-doe");

        assertNotNull(userResponse, "User response should not be null");
        assertSame(userResponseStub, userResponse, "User response should be the same as the stubbed one.");
    }

    @Test
    void testCreateUser_nullRequest() {
        assertThrows(InvalidArgumentException.class, () -> userService.createUser(null), "Should throw an exception when the user request is null.");
    }

    @Test
    void testCreateUser_noPermissions() {
        when(authUtilMock.canCreateUsers()).thenReturn(false);
        assertThrows(InvalidEntityActionException.class, () -> userService.createUser(userRequestStub), "Should throw an exception when the user has no permissions to create users.");
    }

    @Test
    void testCreateUser_duplicatedUsername() {
        when(authUtilMock.canCreateUsers()).thenReturn(true);
        when(userRepositoryMock.existsByUsername(anyString())).thenReturn(true);
        assertThrows(DuplicateEntityException.class, () -> userService.createUser(userRequestStub), "Should throw an exception when the username is duplicated.");
    }

    @Test
    void testCreateUser() {
        when(authUtilMock.canCreateUsers()).thenReturn(true);
        when(userRepositoryMock.existsByUsername(anyString())).thenReturn(false);
        when(userMapperMock.toEntity(any(UserRequest.class))).thenReturn(userStub);
        when(userRepositoryMock.save(any(User.class))).thenReturn(userStub);
        when(userMapperMock.toDTO(any(User.class))).thenReturn(userResponseStub);

        UserResponse userResponse = userService.createUser(userRequestStub);

        assertNotNull(userResponse, "User response should not be null");
        assertSame(userResponseStub, userResponse, "user response should be the same as the stubbed one.");
    }

    @Test
    void testUpdateUser_nullId() {
        assertThrows(InvalidArgumentException.class, () -> userService.updateUser(null, userRequestStub), "Should throw an exception when the user Id is null.");
    }

    @Test
    void testUpdateUser_nullRequest() {
        assertThrows(InvalidArgumentException.class, () -> userService.updateUser(1L, null), "Should throw an exception when the user request is null.");
    }

    @Test
    void testUpdateUser_userNotFound() {
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> userService.updateUser(1L, userRequestStub), "Should throw an exception when the user cannot be found.");
    }

    @Test
    void testUpdateUser_duplicatedUsername() {
        when(authUtilMock.canEditUsers(any(User.class))).thenReturn(true);
        when(userRepositoryMock.existsByUsername(anyString())).thenReturn(true);
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.of(userStub));
        assertThrows(DuplicateEntityException.class, () -> userService.updateUser(1L, userRequestStub), "Should throw an exception when trying to edit the username with a taken one.");
    }

    @Test
    void testUpdateUser() {
        when(authUtilMock.canEditUsers(any(User.class))).thenReturn(true);
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.of(userStub));
        when(userRepositoryMock.existsByUsername(anyString())).thenReturn(false);
        when(userMapperMock.updateEntity(any(UserRequest.class), any(User.class))).thenReturn(userStub);
        when(userRepositoryMock.save(any(User.class))).thenReturn(userStub);
        when(userMapperMock.toDTO(any(User.class))).thenReturn(userResponseStub);

        UserResponse userResponse = userService.updateUser(1L, userRequestStub);

        assertNotNull(userResponse, "User response should not be null");
        assertSame(userResponseStub, userResponse, "User response should be the same as the stubbed one.");
    }

    @Test
    void testUpdateUser_noPermissions() {
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.of(userStub));
        when(authUtilMock.canEditUsers(any(User.class))).thenReturn(false);
        assertThrows(InvalidEntityActionException.class, () -> userService.updateUser(1L, userRequestStub), "Should throw an exception when the logged user doesn't have permissions to update the user.");
    }

    @Test
    void testDeleteUser_nullId() {
        assertThrows(InvalidArgumentException.class, () -> userService.deleteUser(null), "Should throw an exception when the user Id is null.");
    }

    @Test
    void testDeleteUser_deleteAdmin() {
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.of(adminStub));
        when(authUtilMock.canDeleteUsers(any(User.class))).thenReturn(false);

        assertThrows(InvalidEntityActionException.class, () -> userService.deleteUser(1L), "Should throw an exception when trying to delete an admin.");
    }

    @Test
    void testDeleteUser() {
        when(userRepositoryMock.findById(anyLong())).thenReturn(Optional.of(userStub));
        when(authUtilMock.canDeleteUsers(any(User.class))).thenReturn(true);

        userService.deleteUser(1L);
        verify(userRepositoryMock, times(1)).deleteById(anyLong());
    }
}