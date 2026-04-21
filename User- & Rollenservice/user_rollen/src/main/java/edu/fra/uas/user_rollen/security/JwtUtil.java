package edu.fra.uas.user_rollen.security;

import edu.fra.uas.user_rollen.model.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    // Generiert den kryptografischen Schlüssel aus unserem Secret in der application.properties
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Erstellt das Token
    public String generateToken(String username, Role role, String linkedId) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role.name()) // Wir packen die Rolle sicher ins Token
                .claim("linkedId", linkedId) // ... und auch die Matrikelnummer
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
}