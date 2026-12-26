package com.fmi.cooking.recipes.dto;

import java.time.LocalDateTime;

public record ErrorResponse(LocalDateTime timestamp, int statusCode, String message, String requestURI) {
    public ErrorResponse(int statusCode, String message, String requestURI) {
        this(LocalDateTime.now(), statusCode, message, requestURI);
    }
}
