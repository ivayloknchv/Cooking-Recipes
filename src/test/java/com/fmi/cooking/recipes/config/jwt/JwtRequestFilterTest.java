package com.fmi.cooking.recipes.config.jwt;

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

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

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

    @InjectMocks
    private JwtRequestFilter jwtRequestFilter;

    @Test
    void testDoFilterInternal_wrongAuthenticationHeaderPrefix() {
        when(httpServletRequestMock.getHeader(anyString())).thenReturn("Basic ......");
        assertThrows(BadCredentialsException.class, () -> jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock), "Should throw an exception when the authentication header doesn't contain bearer token.");
    }

    @Test
    void testDoFilterInternal_cannotGetUsernameFromJwtToken() {
        when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
        when(jwtUtilMock.getUsernameFromToken(anyString())).thenThrow(new IllegalArgumentException());
        assertThrows(BadCredentialsException.class, () -> jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock), "Should throw an exception the username cannot be retrieved from the Jwt token.");
    }

    @Test
    void testDoFilterInternal_expiredJwtToken() {
        when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
        when(jwtUtilMock.getUsernameFromToken(anyString())).thenThrow(new ExpiredJwtException(new DefaultHeader(Collections.emptyMap()), new DefaultClaims(Collections.emptyMap()), "err"));
        assertThrows(BadCredentialsException.class, () -> jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock), "Should throw an exception the Jwt token is expired.");
    }

    @Test
    void testDoFilterInternal_userNotFound() {
        when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
        when(jwtUtilMock.getUsernameFromToken(anyString())).thenReturn("username");
        when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock), "Should throw an exception when user with the retried from the JWT token username doesn't exists.");
    }

    @Test
    void testDoFilterInternal_invalidToken() {
        when(httpServletRequestMock.getHeader(anyString())).thenReturn("Bearer ......");
        when(jwtUtilMock.getUsernameFromToken(anyString())).thenReturn("username");
        when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.of(userMock));
        when(jwtUtilMock.validateToken(anyString(), any(UserDetails.class))).thenReturn(false);
        assertThrows(BadCredentialsException.class, () -> jwtRequestFilter.doFilterInternal(httpServletRequestMock, httpServletResponseMock, filterChainMock), "Should throw an exception when the JWT token is invalid.");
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
        }
    }
}