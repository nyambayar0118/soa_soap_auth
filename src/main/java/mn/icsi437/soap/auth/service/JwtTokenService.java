package mn.icsi437.soap.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
/**
 * A service class for generating JWT token for the controllers
 */
public class JwtTokenService {

    @Value("${jwt.secret}")
    // Jwt secret key loaded from environment variable
    private String secret;

    // Expiration length in milliseconds
    private final long EXPIRATION = 1000L * 60 * 60; // 1 hour in ms

    /**
     *  Helper method for generating Secretkey from secret value
     * @return Generated secretkey object
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Main method that handles token generation logic 
     * @param userId ID number of the user that token is being generated for
     * @param username Username of the user that token is being generated for
     * @param role Access role of the user that token is being generated for
     * @return Generated JWT token in string format
     */
    public String generateToken(Long userId, String username, String role) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("roles", List.of(role))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(getSigningKey())           
                .compact();
    }

    
    /**
     * Method for extracting all claims from the token
     * @param token The token that is going to be dissected
     * @return Extracted claims object
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Method for extracting username from the token
     * @param token The token that is going to be dissected
     * @return Extracted username
     */
    public String extractUsername(String token) {
        return extractAllClaims(token).get("username", String.class);
    }

    @SuppressWarnings("unchecked")
    /**
     * Method for extracting the roles from the token
     * @param token The token that is going to be dissected
     * @return Extracted roles
     */
    public List<String> extractRoles(String token) {
        return extractAllClaims(token).get("roles", List.class);
    }

    /**
     * Method for extracting userId from the token
     * @param token The token that is going to be dissected
     * @return Extracted User ID
     */
    public Long extractUserId(String token) {
        return Long.parseLong(extractAllClaims(token).getSubject());
    }

    /**
     * Method for validating the token
     * @param token The token that is going to be checked
     * @return Boolean status of the validity
     */
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}