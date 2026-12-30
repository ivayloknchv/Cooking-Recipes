package com.fmi.cooking.recipes.config.jwt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.fmi.cooking.recipes.config.CustomUserDetails;
import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.util.Constants;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {

  private final UserRepository userRepository;

  private final JwtUtil jwtUtil;

  @Qualifier("handlerExceptionResolver")
  private final HandlerExceptionResolver handlerExceptionResolver;

  @Autowired
  private JwtRequestFilter(UserRepository userRepository, JwtUtil jwtUtil, HandlerExceptionResolver handlerExceptionResolver) {
    this.userRepository = userRepository;
    this.jwtUtil = jwtUtil;
    this.handlerExceptionResolver = handlerExceptionResolver;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) {
    try {
      String authorizationHeader = request.getHeader(Constants.AUTHORIZATION_HEADER);
      String username = null;
      String jwtToken = null;
      if (authorizationHeader != null) {
        if (authorizationHeader.startsWith(Constants.BEARER_PREFIX)) {
          jwtToken = authorizationHeader.substring(Constants.BEARER_TOKEN_BEGIN_INDEX);
          username = getUsernameFromToken(jwtToken);
        } else {
          throw new BadCredentialsException(Constants.WRONG_AUTHENTICATION_TYPE);
        }
      }

      if (username != null) {
        User user = getUserByUsername(username);
        UserDetails userDetails = new CustomUserDetails(user);
        if (Boolean.TRUE.equals(jwtUtil.validateToken(jwtToken, userDetails))) {
          UsernamePasswordAuthenticationToken authenticationToken =
              new UsernamePasswordAuthenticationToken(user, null, userDetails.getAuthorities());
          authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
          SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } else {
          throw new BadCredentialsException(Constants.EXPIRED_JWT_TOKEN);
        }
      }
      filterChain.doFilter(request, response);
    } catch (Exception e) {
      log.error(e.getMessage());
      handlerExceptionResolver.resolveException(request, response, null, e);
    }
  }

  private String getUsernameFromToken(String jwtToken) {
    try {
      return jwtUtil.getUsernameFromToken(jwtToken);
    } catch (IllegalArgumentException ex) {
      throw new BadCredentialsException(Constants.UNABLE_TO_GET_JWT_TOKEN, ex);
    } catch (ExpiredJwtException ex) {
      throw new BadCredentialsException(Constants.EXPIRED_JWT_TOKEN, ex);
    }
  }

  private User getUserByUsername(String username) {
    return userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException(
        String.format(Constants.USER_WITH_USERNAME_NOT_FOUND, username)));
  }
}
