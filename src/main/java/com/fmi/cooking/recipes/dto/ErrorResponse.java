package com.fmi.cooking.recipes.dto;

import java.time.LocalDateTime;
import java.time.ZoneId;

public record ErrorResponse(LocalDateTime timestamp, int statusCode, String message, String requestURI) {
  public ErrorResponse(int statusCode, String message, String requestURI) {
    this(LocalDateTime.now(ZoneId.of("UTC")), statusCode, message, requestURI);
  }
}
