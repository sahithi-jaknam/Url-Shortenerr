package com.linkvault.security;

import java.io.IOException;
import java.security.Principal;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        boolean apiPath = path.equals("/api") || path.startsWith("/api/");
        boolean publicPath = path.equals("/api/auth") || path.startsWith("/api/auth/")
                || path.equals("/shorturl") || path.startsWith("/shorturl/")
                || path.equals("/swagger-ui.html") || path.startsWith("/swagger-ui/")
                || path.equals("/v3/api-docs") || path.startsWith("/v3/api-docs/")
                || path.equals("/v3/api-docs.yaml");
        return !apiPath || publicPath;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            unauthorized(response);
            return;
        }

        String token = authorization.substring(7).trim();
        if (token.isEmpty()) {
            unauthorized(response);
            return;
        }

        final Long userId;
        final String username;
        try {
            Claims claims = jwtService.parseToken(token);
            userId = claims.get("userId", Long.class);
            username = claims.getSubject();
        } catch (JwtException | IllegalArgumentException exception) {
            unauthorized(response);
            return;
        }

        if (userId == null || username == null || username.isBlank()) {
            unauthorized(response);
            return;
        }

        request.setAttribute("authenticatedUserId", userId);
        HttpServletRequestWrapper authenticatedRequest = new HttpServletRequestWrapper(request) {
            @Override
            public Principal getUserPrincipal() {
                return () -> username;
            }
        };
        filterChain.doFilter(authenticatedRequest, response);
    }

    private void unauthorized(HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Bearer token");
    }
}
