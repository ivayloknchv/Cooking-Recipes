package com.fmi.cooking.recipes.mapping;

import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.Gender;
import com.fmi.cooking.recipes.vo.UserValidity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserMapper(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse toDTO(User user) {
        return new UserResponse(
                user.getId(),
                user.getDisplayName(),
                user.getUsername(),
                user.getGender(),
                user.getRole(),
                user.getProfilePictureURL(),
                user.getDescription(),
                user.getValidity(),
                user.getRegisteredAt(),
                user.getModifiedAt()
        );
    }

    public User toEntity(UserRequest userRequest) {
        return User.builder()
                .displayName(userRequest.displayName())
                .username(userRequest.username())
                .password(passwordEncoder.encode(userRequest.password()))
                .gender(userRequest.gender())
                .role(userRequest.role())
                .profilePictureURL(resolveProfilePictureURL(userRequest))
                .description(userRequest.description())
                .validity(UserValidity.ACTIVE).build();

    }

    public User updateEntity(UserRequest userRequest, User user) {
        user.setDisplayName(userRequest.displayName());
        user.setUsername(userRequest.username());
        user.setPassword(passwordEncoder.encode(userRequest.password()));
        user.setGender(userRequest.gender());
        user.setRole(userRequest.role());
        user.setProfilePictureURL(resolveProfilePictureURL(userRequest));
        user.setDescription(userRequest.description());
        user.setValidity(userRequest.validity() == null ? UserValidity.ACTIVE : userRequest.validity());

        return user;
    }

    private String resolveProfilePictureURL(UserRequest userRequest) {
        String profilePictureURL = userRequest.profilePictureURL();

        if (profilePictureURL != null && !profilePictureURL.isBlank()) {
            return profilePictureURL;
        }

        return userRequest.gender() == Gender.MALE ?
                Constants.DEFAULT_MALE_AVATAR_PROFILE_PICTURE :
                Constants.DEFAULT_FEMALE_AVATAR_PROFILE_PICTURE;
    }
}
