package com.fmi.cooking.recipes.dto;

import java.time.LocalDateTime;

import com.fmi.cooking.recipes.vo.Gender;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;

public record UserResponse(
    Long id, String displayName, String username, Gender gender, UserRole role, String profilePictureURL,
    String description, UserValidity validity, LocalDateTime registeredAt, LocalDateTime modifiedAt) {
}
