package com.fmi.cooking.recipes.config;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.UserValidity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constants.USER_WITH_USERNAME_NOT_FOUND, username))
        );

        if (user.getValidity() == UserValidity.DEACTIVATED) {
            throw new InvalidEntityActionException(String.format(Constants.USER_DEACTIVATED, username));
        }

        return new CustomUserDetails(user);
    }
}
