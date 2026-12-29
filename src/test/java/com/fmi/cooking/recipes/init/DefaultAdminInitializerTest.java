package com.fmi.cooking.recipes.init;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;

@ExtendWith(MockitoExtension.class)
class DefaultAdminInitializerTest {

  @Mock
  private UserRepository userRepositoryMock;

  @Mock
  private PasswordEncoder passwordEncoderMock;

  @InjectMocks
  private DefaultAdminInitializer defaultAdminInitializer;

  @Test
  void testRun_defaultAdminAlreadyExists() {
    when(userRepositoryMock.existsByUsername(anyString())).thenReturn(true);

    defaultAdminInitializer.run();
    verify(passwordEncoderMock, times(0)).encode(any());
    verify(userRepositoryMock, times(0)).save(any(User.class));
  }

  @Test
  void testRun_defaultAdminDoesNotExistExists() {
    when(userRepositoryMock.existsByUsername(anyString())).thenReturn(false);

    defaultAdminInitializer.run();
    verify(passwordEncoderMock, times(1)).encode(any());
    verify(userRepositoryMock, times(1)).save(any(User.class));
  }
}