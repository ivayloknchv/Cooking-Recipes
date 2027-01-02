package com.fmi.cooking.recipes.web;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.fmi.cooking.recipes.dto.ErrorResponse;
import com.fmi.cooking.recipes.exception.DuplicateEntityException;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidArgumentException;
import com.fmi.cooking.recipes.util.Constants;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(value = { MethodArgumentNotValidException.class })
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public @ResponseBody ErrorResponse handleException(MethodArgumentNotValidException exception, HttpServletRequest request) {
    String message = exception.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage).collect(Collectors.joining("; "));
    return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), message, request.getRequestURI());
  }

  @ExceptionHandler(value = { InvalidArgumentException.class })
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public @ResponseBody ErrorResponse handleException(InvalidArgumentException exception, HttpServletRequest request) {
    return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), exception.getMessage(), request.getRequestURI());
  }

  @ExceptionHandler(value = { HttpMessageNotReadableException.class })
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public @ResponseBody ErrorResponse handleException(HttpMessageNotReadableException exception, HttpServletRequest request) {
    return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), Constants.MISSING_OR_MALFORMED_REQUEST_BODY, request.getRequestURI());
  }

  @ExceptionHandler(value = { AccessDeniedException.class })
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public @ResponseBody ErrorResponse handleException(AccessDeniedException exception, HttpServletRequest request) {
    return new ErrorResponse(HttpStatus.FORBIDDEN.value(), exception.getMessage(), request.getRequestURI());
  }

  @ExceptionHandler(value = { EntityNotFoundException.class })
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public @ResponseBody ErrorResponse handleException(EntityNotFoundException exception, HttpServletRequest request) {
    return new ErrorResponse(HttpStatus.NOT_FOUND.value(), exception.getMessage(), request.getRequestURI());
  }

  @ExceptionHandler(value = { DuplicateEntityException.class })
  @ResponseStatus(HttpStatus.CONFLICT)
  public @ResponseBody ErrorResponse handleException(DuplicateEntityException exception, HttpServletRequest request) {
    return new ErrorResponse(HttpStatus.CONFLICT.value(), exception.getMessage(), request.getRequestURI());
  }

  @ExceptionHandler(value = { BadCredentialsException.class })
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public @ResponseBody ErrorResponse handleException(BadCredentialsException exception, HttpServletRequest request) {
    return new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), exception.getMessage(), request.getRequestURI());
  }

  @ExceptionHandler(value = { Exception.class })
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public @ResponseBody ErrorResponse handleException(Exception exception, HttpServletRequest request) {
    return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), exception.getMessage(), request.getRequestURI());
  }
}
