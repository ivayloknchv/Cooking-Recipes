package com.fmi.cooking.recipes.mapping;

import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.Gender;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@ExtendWith(MockitoExtension.class)
class UserMapperTest {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final UserMapper userMapper = new UserMapper(passwordEncoder);

    @Test
    void testToDTO() {
        User userStub = User.builder().id(1L).displayName("Admin User").username("admin")
                .gender(Gender.MALE).role(UserRole.ADMIN).profilePictureURL("https://example/picture.png")
                .validity(UserValidity.ACTIVE).registeredAt(LocalDateTime.of(2026, 12, 1, 12, 30))
                .modifiedAt(LocalDateTime.of(2026, 12, 20, 10, 30)).build();

        UserResponse userResponse = userMapper.toDTO(userStub);

        assertEquals(1, userResponse.id(), "ID should be 1.");
        assertEquals("Admin User", userResponse.displayName(), "Display name should be 'Admin User'.");
        assertEquals("admin", userResponse.username(), "Username should be 'admin'.");
        assertEquals(Gender.MALE, userResponse.gender(), "Gender should be 'MALE'.");
        assertEquals(UserRole.ADMIN, userResponse.role(), "Role should be 'ADMIN'.");
        assertEquals("https://example/picture.png", userResponse.profilePictureURL(), "Profile picture URL should be 'https://example/picture.png'.");
        assertEquals(UserValidity.ACTIVE, userResponse.validity(), "Validity should be 'ACTIVE'.");
        assertEquals(LocalDateTime.of(2026, 12, 1, 12, 30), userResponse.registeredAt(), "Registration should be on 01.12.2026, at 12:30.");
        assertEquals(LocalDateTime.of(2026, 12, 20, 10, 30), userResponse.modifiedAt(), "Modification should be on 20.12.2026, at 10:30.");
    }

    @Test
    void testToEntity_defaultProfilePicture() {
        UserRequest userRequestStub = new UserRequest("Jane Doe", "jane_doe", "123456",
                Gender.FEMALE, UserRole.USER, null, "My profile", null);

        User user = userMapper.toEntity(userRequestStub);

        assertEquals("Jane Doe", user.getDisplayName(), "Display name should be 'Jane Doe'.");
        assertEquals("jane_doe", user.getUsername(), "Username should be 'jane_doe'.");
        assertNotEquals("123456", user.getPassword(), "Password should be encrypted.");
        assertEquals(Gender.FEMALE, user.getGender(), "Gender should be 'FEMALE'.");
        assertEquals(UserRole.USER, user.getRole(), "Role should be 'USER'.");
        assertEquals(Constants.DEFAULT_FEMALE_AVATAR_PROFILE_PICTURE, user.getProfilePictureURL(), "Profile picture should be the default one for females.");
        assertEquals("My profile", user.getDescription(), "Description should be 'My Profile'.");
        assertEquals(UserValidity.ACTIVE, user.getValidity(), "Validity should be 'ACTIVE'.");
    }

    @Test
    void testToEntity_providedProfilePicture() {
        UserRequest userRequestStub = new UserRequest("John Doe", "john_doe", "123456",
                Gender.MALE, UserRole.USER, "https://example/picture.png", "My profile", null);

        User user = userMapper.toEntity(userRequestStub);

        assertEquals("John Doe", user.getDisplayName(), "Display name should be 'John Doe'.");
        assertEquals("john_doe", user.getUsername(), "Username should be 'john_doe'.");
        assertNotEquals("123456", user.getPassword(), "Password should be encrypted.");
        assertEquals(Gender.MALE, user.getGender(), "Gender should be 'MALE'.");
        assertEquals(UserRole.USER, user.getRole(), "Role should be 'USER'.");
        assertEquals("https://example/picture.png", user.getProfilePictureURL(), "Profile picture should be 'https://example/picture.png'.");
        assertEquals("My profile", user.getDescription(), "Description should be 'My Profile'.");
        assertEquals(UserValidity.ACTIVE, user.getValidity(), "Validity should be 'ACTIVE'.");
    }

    @Test
    void testUpdateEntity() {
        User userStub = User.builder().id(1L).displayName("Admin User").username("admin")
                .gender(Gender.MALE).role(UserRole.ADMIN).build();

        UserRequest userRequestStub = new UserRequest("John Doe", "john_doe", "12345678",
                Gender.MALE, UserRole.USER, null, "My profile", UserValidity.SUSPENDED);

        userMapper.updateEntity(userRequestStub, userStub);

        assertEquals("John Doe", userStub.getDisplayName(), "Display name should be 'John Doe'.");
        assertEquals("john_doe", userStub.getUsername(), "Username should be 'john_doe'.");
        assertNotEquals("123456", userStub.getPassword(), "Password should be encrypted.");
        assertEquals(Gender.MALE, userStub.getGender(), "Gender should be 'MALE'.");
        assertEquals(UserRole.USER, userStub.getRole(), "Role should be 'USER'.");
        assertEquals(Constants.DEFAULT_MALE_AVATAR_PROFILE_PICTURE, userStub.getProfilePictureURL(), "Profile picture should be the default one for males.");
        assertEquals("My profile", userStub.getDescription(), "Description should be 'My Profile'.");
        assertEquals(UserValidity.SUSPENDED, userStub.getValidity(), "Validity should be 'SUSPENDED'.");
    }
}