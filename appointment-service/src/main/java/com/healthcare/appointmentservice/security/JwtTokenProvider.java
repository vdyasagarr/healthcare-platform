package com.healthcare.appointmentservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    public String generateToken(Authentication authentication) {
        // Implementation to be added
        return null;
    }

    public String generateTokenFromEmail(String email) {
        // Implementation to be added
        return null;
    }

    public String getEmailFromToken(String token) {
        // Implementation to be added
        return null;
    }

    public boolean validateToken(String token) {
        // Implementation to be added
        return false;
    }

    public Claims getClaimsFromToken(String token) {
        // Implementation to be added
        return null;
    }

    protected SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

}
