package com.fmi.cooking.recipes.init;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.util.Constants;
import com.fmi.cooking.recipes.vo.Gender;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultAdminInitializer implements CommandLineRunner {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${default.admin.password}")
    private String defaultAdminPassword;

    @Autowired
    public DefaultAdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername(Constants.ADMIN_USERNAME)) {
            return;
        }

        User user = User.builder()
                .displayName(Constants.ADMIN_DISPLAY_NAME)
                .username(Constants.ADMIN_USERNAME)
                .password(passwordEncoder.encode(defaultAdminPassword))
                .gender(Gender.MALE)
                .role(UserRole.ADMIN)
                .profilePictureURL(Constants.DEFAULT_MALE_AVATAR_PROFILE_PICTURE)
                .validity(UserValidity.ACTIVE)
                .build();

        userRepository.save(user);
    }
}
