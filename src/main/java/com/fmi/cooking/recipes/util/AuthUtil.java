package com.fmi.cooking.recipes.util;

import com.fmi.cooking.recipes.entity.Recipe;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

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

    public boolean canCreateUsers() {
        User loggedUser = getLoggedUser();
        if (loggedUser == null) {
            return true;
        }

        return loggedUser.getRole() == UserRole.ADMIN && loggedUser.getValidity() == UserValidity.ACTIVE;
    }

    public boolean canEditUsers(User user) {
        User loggedUser = getLoggedUser();
        if (loggedUser == null) {
            return false;
        }

        if (loggedUser.getRole() != UserRole.ADMIN || loggedUser.getValidity() != UserValidity.ACTIVE) {
            return false;
        }

        return user.getRole() != UserRole.ADMIN  || user.getId().equals(loggedUser.getId());
    }

    public boolean canDeleteUsers(User user) {
        User loggedUser = getLoggedUser();
        if (loggedUser == null) {
            return false;
        }

        if (loggedUser.getValidity() != UserValidity.ACTIVE) {
            return false;
        }

        return loggedUser.getRole() == UserRole.ADMIN && user.getRole() != UserRole.ADMIN;
    }

    public boolean canCreateRecipes() {
        User loggedUser = getLoggedUser();
        if (loggedUser == null) {
            return false;
        }

        return loggedUser.getValidity() == UserValidity.ACTIVE;
    }

    public boolean canEditRecipes(Recipe recipe) {
        User loggedUser = getLoggedUser();
        if (loggedUser == null) {
            return false;
        }

        if (loggedUser.getValidity() != UserValidity.ACTIVE) {
            return false;
        }

        return loggedUser.getRole() == UserRole.ADMIN || recipe.getAuthor().getId().equals(loggedUser.getId());
    }
}
