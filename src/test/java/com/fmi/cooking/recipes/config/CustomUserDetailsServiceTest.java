package com.fmi.cooking.recipes.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

  private static User activeUserStub;
  private static User deactivatedUserStub;
  @Mock
  private UserRepository userRepository;
  @InjectMocks
  private CustomUserDetailsService userDetailsService;

  @BeforeAll
  static void setUp() {
    activeUserStub = User.builder().id(1L).displayName("Admin User").username("admin").password("123456").role(UserRole.ADMIN).validity(UserValidity.ACTIVE).build();
    deactivatedUserStub = User.builder().id(2L).displayName("Jane Doe").username("jane-doe").password("123456").role(UserRole.USER).validity(UserValidity.DEACTIVATED).build();
  }

  @Test
  void testLoadUserByUsername_userNotFound() {
    when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
    assertThrows(EntityNotFoundException.class, () -> userDetailsService.loadUserByUsername("admin"), "Should throw an exception when the user cannot be found.");
  }

  @Test
  void testLoadUserByUsername_deactivationUser() {
    when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(deactivatedUserStub));
    assertThrows(InvalidEntityActionException.class, () -> userDetailsService.loadUserByUsername("jane-does"), "Should throw an exception when the user is deactivated.");
  }

  @Test
  void testLoadUserByUsername() {
    when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(activeUserStub));

    UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

    assertNotNull(userDetails, "User details should not be null");

    assertEquals("admin", userDetails.getUsername(), "Username should be 'admin'.");
    assertEquals("123456", userDetails.getPassword(), "Password should be '123456'.");
    Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
    assertNotNull(authorities, "Authorities collection should not be null.");
    assertEquals(1, authorities.size(), "Only one authority should be present.");
    assertEquals("ROLE_ADMIN", new ArrayList<>(authorities).getFirst().getAuthority(), "Authority should be 'ROLE_ADMIN'.");
  }
}