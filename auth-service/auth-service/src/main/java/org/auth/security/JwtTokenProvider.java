package org.auth.security;

import io.jsonwebtoken.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class JwtTokenProvider {
    private static final Logger logger = Logger.getLogger(JwtTokenProvider.class);

    private final String jwtSecretKey;
    private final long jwtExpirationMs;


    public JwtTokenProvider(
            @ConfigProperty(name = "app.jwt.secret-key") String jwtSecretKey,
            @ConfigProperty(name = "app.jwt.expiration-ms") long jwtExpirationMs) {
        this.jwtSecretKey = jwtSecretKey;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public String generateToken(UserPrincipal userPrincipal) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        List<String> roles = (List<String>) userPrincipal.getAuthorities();

        return Jwts.builder()
                .setSubject(userPrincipal.getEmail())        // sub = email
                .claim("id", userPrincipal.getId())          // numeric id
                .claim("email", userPrincipal.getEmail())    // email claim
                .claim("roles", roles)                       // roles array
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, jwtSecretKey)
                .compact();
    }

    public String getEmailFromJWT(String token) {
        io.jsonwebtoken.Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtSecretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    public Long getUserIdFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtSecretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("id", Long.class);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(jwtSecretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException ex) {
            logger.error("Invalid JWT token", ex);
        } catch (ExpiredJwtException ex) {
            logger.error("Expired JWT token", ex);
        } catch (UnsupportedJwtException ex) {
            logger.error("Unsupported JWT token", ex);
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims string is empty", ex);
        }
        return false;
    }
}
