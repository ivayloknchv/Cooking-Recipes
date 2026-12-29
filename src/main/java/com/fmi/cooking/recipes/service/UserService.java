package com.fmi.cooking.recipes.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;

public interface UserService {
  Page<UserResponse> getUsers(Pageable pageable);

  UserResponse getUserById(Long id);

  UserResponse getUserByUsername(String username);

  UserResponse createUser(UserRequest userRequest);

  UserResponse updateUser(Long id, UserRequest userRequest);

  void deleteUser(Long id);
}
