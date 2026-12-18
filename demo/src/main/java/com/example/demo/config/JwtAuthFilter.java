package com.example.demo.config;

import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public void doFilterInternal(HttpServletRequest httpServletRequest,
                                 HttpServletResponse httpServletResponse,
                                 FilterChain filterChain) throws ServletException, IOException {

        String authHeader =
                httpServletRequest.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(httpServletRequest, httpServletResponse);
            return;
        }

        String token = authHeader.substring(7);

        try {
            String username = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);
            String tokenId = jwtService.extractTokenId(token);

            if (username == null || role == null || tokenId == null) {
                httpServletResponse.sendError(401, "Invalid Token");
                return;
            }

            boolean validSession = refreshTokenRepository
                    .existsByAccessTokenIdAndUser_UsernameAndExpiryDateAfter(
                            tokenId,
                            username,
                            Instant.now()
                    );

            if (!validSession) {
                SecurityContextHolder.clearContext();
                httpServletResponse.sendError(401, "Token revoked or expired");
                return;
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                var authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + role)
                );

                var authentication = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }
        } catch (JwtException | IllegalArgumentException ex) {

            SecurityContextHolder.clearContext();
            httpServletResponse.sendError(401, "Invalid or expired JWT");

            return;
        }

        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }
}
