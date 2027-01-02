package com.fmi.cooking.recipes.util.security;

import org.springframework.stereotype.Service;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.util.AuthUtil;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserSecurityService {

  private final AuthUtil authUtil;

  private final UserRepository userRepository;

  public boolean canCreateUser() {
    User loggedUser = authUtil.getLoggedUser();
    if (loggedUser == null) {
      return false;
    }

    return loggedUser.getRole() == UserRole.ADMIN && loggedUser.getValidity() == UserValidity.ACTIVE;
  }

  public boolean canEditUser(Long userId) {
    User loggedUser = authUtil.getLoggedUser();
    if (loggedUser == null || loggedUser.getRole() != UserRole.ADMIN || loggedUser.getValidity() != UserValidity.ACTIVE) {
      return false;
    }

    User targetUser = userRepository.findById(userId)
        .orElseThrow(() -> new EntityNotFoundException(String.format(Constants.USER_WITH_ID_NOT_FOUND, userId)));

    return targetUser.getRole() != UserRole.ADMIN || targetUser.getId().equals(loggedUser.getId());
  }

  public boolean canDeleteUser(Long userId) {
    User loggedUser = authUtil.getLoggedUser();
    if (loggedUser == null || loggedUser.getRole() != UserRole.ADMIN || loggedUser.getValidity() != UserValidity.ACTIVE) {
      return false;
    }

    User targetUser = userRepository.findById(userId)
        .orElseThrow(() -> new EntityNotFoundException(String.format(Constants.USER_WITH_ID_NOT_FOUND, userId)));

    return targetUser.getRole() != UserRole.ADMIN;
  }
}
