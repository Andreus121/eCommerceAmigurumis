package com.rincongurumi.backend.config;

import com.rincongurumi.backend.service.CustomUserDetailsService;
import com.rincongurumi.backend.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Filter for JWT authentication for https requests
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    // Constructor
    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    // Filter implementation
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request, // HttpServletRequest object
            @NonNull HttpServletResponse response, // HttpServletResponse object
            @NonNull FilterChain filterChain // FilterChain object
    ) throws ServletException, IOException {
        // Get the Authorization header from the request
        final String authHeader = request.getHeader("Authorization");
        
        // If the Authorization header is null or doesn't start with "Bearer ", continue the filter chain without authentication
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract the JWT from the Authorization header
        final String jwt = authHeader.substring(7);
        try {
            // Extract the username from the JWT
            final String userEmail = jwtService.extractUsername(jwt);
            
            // If the username is not null and there is no authentication in the SecurityContext
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Load the user details from the user details service
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
                // Validate the JWT and set the authentication in the SecurityContext if valid
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    // Create an authentication token and set it in the SecurityContext
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    // Set the details of the authentication token and set it in the SecurityContext
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception ignored) {
            // Invalid token or user not found, continue the filter chain without authentication
        }
        filterChain.doFilter(request, response);
    }
}
