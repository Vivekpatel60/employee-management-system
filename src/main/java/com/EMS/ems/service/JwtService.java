
package com.EMS.ems.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
/** Creates and verifies signed JWTs using the secret and lifetime from configuration. */
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration;

    /** Decodes the configured Base64 secret into the HMAC signing key. */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /** Creates a signed token containing the principal, role, issue time, and expiry. */
    public String generateToken(String username, String role) {

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis() + expiration)
                )
                .signWith(getSigningKey())
                .compact();
    }

    /** Reads the username only after verifying the token signature. */
    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }

    /** Returns false for expired, malformed, or incorrectly signed tokens. */
    public boolean isTokenValid(String token) {

        try {
            extractAllClaims(token);
            return true;
        } catch (io.jsonwebtoken.JwtException |
                 IllegalArgumentException ex) {
            return false;
        }
    }

    /** Parses a signed token and verifies it with this application's signing key. */
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Converts the configured token lifetime from milliseconds to seconds. */
    public long getExpirationSeconds() {
        return expiration / 1000;
    }
}
