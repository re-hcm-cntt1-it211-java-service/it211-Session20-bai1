package com.example.bt1.security;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import com.example.bt1.entity.Employee;
import com.example.bt1.entity.Role;

@Component
public class JwtService {
    private final Key signingKey;
    private final long accessMinutes;
    private final long refreshDays;

    JwtService(@Value("${app.jwt.secret}") String secret,
               @Value("${app.jwt.access-token-minutes}") long accessMinutes,
               @Value("${app.jwt.refresh-token-days}") long refreshDays) {
        String padded = java.util.Base64.getEncoder().encodeToString(secret.repeat(2).getBytes());
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(padded));
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public String generateAccessToken(Employee employee) {
        List<String> roles = employee.getRoles().stream().map(Role::getName).toList();
        return buildToken(employee.getUsername(), roles, accessMinutes * 60);
    }

    public String generateRefreshToken(Employee employee) {
        List<String> roles = employee.getRoles().stream().map(Role::getName).toList();
        return buildToken(employee.getUsername(), roles, refreshDays * 24 * 60 * 60);
    }

    private String buildToken(String subject, List<String> roles, long seconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(subject)
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(seconds)))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        Claims claims = getClaims(token);
        return claims.getSubject().equals(userDetails.getUsername()) && claims.getExpiration().after(new Date());
    }

    private Claims getClaims(String token) {
        return Jwts.parser().verifyWith((javax.crypto.SecretKey) signingKey).build().parseSignedClaims(token).getPayload();
    }
}
