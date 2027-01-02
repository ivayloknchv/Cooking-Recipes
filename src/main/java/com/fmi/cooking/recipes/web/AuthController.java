package com.fmi.cooking.recipes.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.fmi.cooking.recipes.config.jwt.JwtUtil;
import com.fmi.cooking.recipes.dto.LoginRequest;
import com.fmi.cooking.recipes.dto.LoginResponse;
import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.service.UserService;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.UserRole;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final UserService userService;

  private final AuthenticationManager authenticationManager;

  private final JwtUtil jwtUtil;

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest userRequest) {
    if (!userRequest.role().equals(UserRole.USER)) {
      throw new AccessDeniedException(
          String.format(Constants.CANNOT_SELF_REGISTER, userRequest.role()));
    }

    UserResponse userResponse = userService.createUser(userRequest);
    return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/users/{id}").buildAndExpand(userResponse.id()).toUri()).body(userResponse);
  }

  @PostMapping("/login")
  @ResponseStatus(HttpStatus.OK)
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password()));

    UserResponse userResponse = userService.getUserByUsername(loginRequest.username());
    String jwtToken = jwtUtil.generateToken(loginRequest.username());
    LoginResponse loginResponse = new LoginResponse(userResponse, jwtToken);
    return ResponseEntity.ok(loginResponse);
  }
}
