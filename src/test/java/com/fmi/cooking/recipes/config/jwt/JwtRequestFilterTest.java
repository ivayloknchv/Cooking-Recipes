package com.fmi.cooking.recipes.config.jwt;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.impl.DefaultClaims;
import io.jsonwebtoken.impl.DefaultHeader;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtRequestFilterTest {

  @Mock
  private UserRepository userRepositoryMock;

  @Mock
  private JwtUtil jwtUtilMock;

  @Mock
  private HttpServletRequest httpServletRequestMock;

  @Mock
  private HttpServletResponse httpServletResponseMock;

  @Mock
  private FilterChain filterChainMock;

  @Mock
  private User userMock;

  @Mock
  private SecurityContext securityContextMock;

  @Mock
  private HandlerExceptionResolver handlerExceptionResolverMock;

  @InjectMocks
  private JwtRequestFilter jwtRequestFilter;

  @Test
  void testDoFilterInternal_wrongAuthenticationHeaderPrefix() {
    when(httpServletRequestMock.getHeader(anyString())).thenReturn("Basic ......");

    jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock);

    verify(handlerExceptionResolverMock, times(1)).resolveException(any(HttpServletRequest.class), any(HttpServletResponse.class), isNull(), any(BadCredentialsException.class));
  }

  @Test
  void testDoFilterInternal_cannotGetUsernameFromJwtToken() {
    when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
    when(jwtUtilMock.getUsernameFromToken(anyString())).thenThrow(new IllegalArgumentException());

    jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock);

    verify(handlerExceptionResolverMock, times(1)).resolveException(any(HttpServletRequest.class), any(HttpServletResponse.class), isNull(), any(BadCredentialsException.class));
  }

  @Test
  void testDoFilterInternal_expiredJwtToken() {
    when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
    when(jwtUtilMock.getUsernameFromToken(anyString())).thenThrow(new ExpiredJwtException(new DefaultHeader(Collections.emptyMap()), new DefaultClaims(Collections.emptyMap()), "err"));

    jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock);

    verify(handlerExceptionResolverMock, times(1)).resolveException(any(HttpServletRequest.class), any(HttpServletResponse.class), isNull(), any(BadCredentialsException.class));
  }

  @Test
  void testDoFilterInternal_userNotFound() {
    when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
    when(jwtUtilMock.getUsernameFromToken(anyString())).thenReturn("username");
    when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.empty());

    jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock);

    verify(handlerExceptionResolverMock, times(1)).resolveException(any(HttpServletRequest.class), any(HttpServletResponse.class), isNull(), any(EntityNotFoundException.class));
  }

  @Test
  void testDoFilterInternal_invalidToken() {
    when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
    when(jwtUtilMock.getUsernameFromToken(anyString())).thenReturn("username");
    when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.of(userMock));
    when(jwtUtilMock.validateToken(anyString(), any(UserDetails.class))).thenReturn(false);

    jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock);

    verify(handlerExceptionResolverMock, times(1)).resolveException(any(HttpServletRequest.class), any(HttpServletResponse.class), isNull(), any(BadCredentialsException.class));
  }

  @Test
  void testDoFilterInternal() throws ServletException, IOException {
    try (MockedStatic<SecurityContextHolder> securityContextHolderMockedStatic = mockStatic(SecurityContextHolder.class)) {
      securityContextHolderMockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContextMock);
      when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
      when(jwtUtilMock.getUsernameFromToken(anyString())).thenReturn("username");
      when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.of(userMock));
      when(jwtUtilMock.validateToken(anyString(), any(UserDetails.class))).thenReturn(true);

      jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock);
      verify(filterChainMock, times(1)).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
      verify(handlerExceptionResolverMock, times(0)).resolveException(any(HttpServletRequest.class), any(HttpServletResponse.class), isNull(), any(Exception.class));
    }
  }
}