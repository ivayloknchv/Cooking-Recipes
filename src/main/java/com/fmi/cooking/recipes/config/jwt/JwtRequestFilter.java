package com.fmi.cooking.recipes.config.jwt;

import com.fmi.cooking.recipes.config.CustomUserDetails;
import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.util.Constants;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
@Order
public class JwtRequestFilter extends OncePerRequestFilter {
    private final UserRepository userRepository;

    private final JwtUtil jwtUtil;

    @Autowired
    private JwtRequestFilter(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorizationHeader = request.getHeader(Constants.AUTHORIZATION_HEADER);
        String username = null;
        String jwtToken = null;
        if (authorizationHeader != null) {
            if (authorizationHeader.startsWith(Constants.BEARER_PREFIX)) {
                jwtToken = authorizationHeader.substring(Constants.BEARER_TOKEN_BEGIN_INDEX);
                username = getUsernameFromToken(jwtToken);
            } else {
                log.error(Constants.WRONG_JWT_PREFIX);
                throw new BadCredentialsException(Constants.WRONG_JWT_PREFIX);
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
    }

    private String getUsernameFromToken(String jwtToken) {
        try {
            return jwtUtil.getUsernameFromToken(jwtToken);
        } catch (IllegalArgumentException ex) {
            log.error(Constants.UNABLE_TO_GET_JWT_TOKEN);
            throw new BadCredentialsException(Constants.UNABLE_TO_GET_JWT_TOKEN, ex);
        } catch (ExpiredJwtException ex) {
            log.error(Constants.EXPIRED_JWT_TOKEN);
            throw new BadCredentialsException(Constants.EXPIRED_JWT_TOKEN, ex);
        }
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constants.USER_WITH_USERNAME_NOT_FOUND, username)));
    }
}
