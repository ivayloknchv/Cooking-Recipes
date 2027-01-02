package com.fmi.cooking.recipes.config;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.UserValidity;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user = userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException(
        String.format(Constants.USER_WITH_USERNAME_NOT_FOUND, username))
    );

    if (user.getValidity() == UserValidity.DEACTIVATED) {
      throw new AccessDeniedException(String.format(Constants.USER_DEACTIVATED, username));
    }

    return new CustomUserDetails(user);
  }
}
