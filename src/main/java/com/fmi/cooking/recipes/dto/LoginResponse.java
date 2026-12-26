package com.fmi.cooking.recipes.dto;

public record LoginResponse(UserResponse user, String jwtToken) {
}
