package com.fmi.cooking.recipes.config;

import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.vo.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CustomUserDetailsTest {

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        User userStub = User.builder().username("admin").password("123456").role(UserRole.ADMIN).build();
        userDetails = new CustomUserDetails(userStub);
    }

    @Test
    void testGetAuthorities() {
        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

        assertNotNull(authorities, "Authorities collection should not be null.");
        assertEquals(1, authorities.size(), "Only one authority should be present.");
        assertEquals("ROLE_ADMIN", new ArrayList<>(authorities).getFirst().getAuthority(), "Authority should be 'ROLE_ADMIN'.");
    }

    @Test
    void testGetPassword() {
        assertEquals("123456", userDetails.getPassword(), "Password should be '123456'.");
    }

    @Test
    void testGetUsername() {
        assertEquals("admin", userDetails.getUsername(), "Username should be 'admin'.");
    }
}