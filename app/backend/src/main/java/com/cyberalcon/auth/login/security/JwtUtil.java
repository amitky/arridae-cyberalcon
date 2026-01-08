package com.cyberalcon.auth.login.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey secretKey;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Generate Token WITHOUT exposing userId
    public String generateToken(String username, String roles, String userType, Long clientId) {
        return Jwts.builder()
                .setSubject(username)             // sub claim (standard)
                .claim("roles", roles)
                .claim("userType", userType)
                .claim("clientId", clientId)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(System.currentTimeMillis() + expirationMs)
                )
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    // Extract All Claims
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Extract Username (sub)
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract Roles
    public String extractRoles(String token) {
        return extractAllClaims(token).get("roles", String.class);
    }

    // Extract User Type
    public String extractUserType(String token) {
        return extractAllClaims(token).get("userType", String.class);
    }

    // Extract Client ID
    public Long extractClientId(String token) {
        Object clientId = extractAllClaims(token).get("clientId");
        return clientId == null ? null : Long.valueOf(clientId.toString());
    }

    // Validate Token
    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
