package com.rincongurumi.backend.service;

import com.rincongurumi.backend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

// This service is responsible for generating and validating JWT tokens for user authentication.
@Service
public class JwtService {

    // The secret key used for signing the JWT tokens.
    private final SecretKey signingKey;
    // The expiration time for the JWT tokens in milliseconds.
    private final long expirationMs;

    // Constructor that initializes the JwtService with the secret key and expiration time from application properties.
    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    // Generates a JWT token for the given user.
    public String generateToken(User user) {
        Date now = new Date(); // Current time
        Date expiry = new Date(now.getTime() + expirationMs); // Expiration time for the token

        return Jwts.builder() // Start building the JWT token
                .subject(user.getEmail()) // Set the subject of the token to the user's email
                .claims(Map.of( // Add custom claims to the token
                        "role", user.getRole().name(),
                        "userId", user.getId()
                ))
                .issuedAt(now) // Set the issued at time to the current time
                .expiration(expiry) // Set the expiration time for the token
                .signWith(signingKey) // Sign the token with the secret key
                .compact();
    }

    // Extracts the username (email) from the given JWT token.
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Validates the given JWT token against the provided user details.
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // Checks if the given JWT token has expired.
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    // Extracts a specific claim from the given JWT token using the provided claims resolver function.
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }
}
