package com.fmi.cooking.recipes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "Username cannot be blank.") @Pattern(regexp = "^\\w+$", message = "Username must contain word characters only.") @Size(max = 15, message = "Username cannot be longer than 15 symbols.") String username,
    @NotBlank(message = "Password cannot be blank.") @Size(min = 8, message = "Password must be at least 8 symbols long.") @Pattern(regexp = "^(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$", message = "Password must contain at least one digit and one special symbol.") String password) {
}
