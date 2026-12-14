package com.cinema.config;

import com.cinema.entity.User;
import com.cinema.repository.UserRepository;
import com.cinema.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            final String userEmail = jwtUtil.extractEmail(jwt);
            final String userRole = jwtUtil.extractRole(jwt);

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (jwtUtil.isTokenValid(jwt, userEmail)) {
                    Integer tokenVer = jwtUtil.extractTokenVersion(jwt);
                    User user = userRepository.findByEmail(userEmail).orElse(null);
                    boolean versionMatches = user != null
                            && (tokenVer == null || tokenVer.equals(user.getTokenVersion()));

                    if (versionMatches) {
                        var authorities = Collections.singletonList(
                                new SimpleGrantedAuthority("ROLE_" + userRole) // Важно: префикс ROLE_
                        );

                        var authToken = new UsernamePasswordAuthenticationToken(
                                userEmail, null, authorities);

                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }
            }
        } catch (Exception e) {
            // Если токен невалиден, просто не устанавливаем контекст
            // Ошибку обработает GlobalExceptionHandler или Spring Security
        }

        filterChain.doFilter(request, response);
    }
}