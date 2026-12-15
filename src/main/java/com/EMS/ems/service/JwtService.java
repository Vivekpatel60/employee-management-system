
    package com.EMS.ems.service;

    import io.jsonwebtoken.Claims;
    import io.jsonwebtoken.Jwts;
    import io.jsonwebtoken.io.Decoders;
    import io.jsonwebtoken.security.Keys;

    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.stereotype.Service;

    import javax.crypto.SecretKey;
    import java.util.Date;
    //token generate kare che
    @Service
    public class JwtService {

        @Value("${app.jwt.secret}")
        private String secret;

        @Value("${app.jwt.expiration}")
        private long expiration;

        private SecretKey getSigningKey() {
            byte[] keyBytes = Decoders.BASE64.decode(secret);
            return Keys.hmacShaKeyFor(keyBytes);
        }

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

        public String extractUsername(String token) {

            return extractAllClaims(token).getSubject();
        }

        public boolean isTokenValid(String token) {

            try {
                extractAllClaims(token);
                return true;
            } catch (io.jsonwebtoken.JwtException |
                     IllegalArgumentException ex) {
                return false;
            }
        }

        private Claims extractAllClaims(String token) {

            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        }

        public long getExpirationSeconds() {
            return expiration / 1000;
        }
    }
