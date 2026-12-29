package com.fmi.cooking.recipes.web;

import com.fmi.cooking.recipes.config.jwt.JwtUtil;
import com.fmi.cooking.recipes.dto.LoginRequest;
import com.fmi.cooking.recipes.dto.LoginResponse;
import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.service.UserService;
import com.fmi.cooking.recipes.vo.UserRole;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthController(UserService userService, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest userRequest) {
        if (!userRequest.role().equals(UserRole.USER)) {
            throw new InvalidEntityActionException(
                    String.format("Role: '%s' is invalid. You can self-register only in 'USER' role.",
                            userRequest.role()));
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
