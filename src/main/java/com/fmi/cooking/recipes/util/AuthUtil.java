package com.fmi.cooking.recipes.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.fmi.cooking.recipes.entity.User;

@Component
public class AuthUtil {
  public User getLoggedUser() {
    SecurityContext context = SecurityContextHolder.getContext();
    Authentication authentication = context.getAuthentication();
    if (authentication != null) {
      Object principal = authentication.getPrincipal();
      if (principal instanceof User user) {
        return user;
      }
    }
    return null;
  }
}
