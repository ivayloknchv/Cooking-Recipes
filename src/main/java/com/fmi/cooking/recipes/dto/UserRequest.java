package com.fmi.cooking.recipes.dto;

import com.fmi.cooking.recipes.vo.Gender;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "Display name cannot be blank.") @Size(max = 64, message = "Display name cannot be longer than 64 symbols.") String displayName,
        @NotBlank(message = "Username cannot be blank.") @Pattern(regexp = "^\\w+$", message = "Username must contain word characters only.") @Size(max = 15, message = "Username cannot be longer than 15 symbols.") String username,
        @NotBlank(message = "Password cannot be blank.") @Size(min = 8, message = "Password must be at least 8 symbols long.") @Pattern(regexp = "^(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$", message = "Password must contain at least one digit and one special symbol.") String password,
        @NotNull(message = "Message cannot be blank.") Gender gender,
        @NotNull(message = "Role cannot be null.") UserRole role,
        @Pattern(regexp = "^(data:([\\w+.-]+/[\\w+.-]+)?(;charset=[\\w-]+)?(;base64)?,[\\w!$&'()*+,;=\\-.~:@/?%\\s]+|https?://[^\\s/$.?#].\\S*)$", flags = Pattern.Flag.CASE_INSENSITIVE, message = "Profile picture URL is not in valid format.") String profilePictureURL,
        @Size(max = 512, message = "Description cannot be longer than 512 symbols.") String description,
        UserValidity validity) {
}
