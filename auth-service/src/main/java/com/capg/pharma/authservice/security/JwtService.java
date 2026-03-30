package com.capg.pharma.authservice.security;

import com.capg.pharma.authservice.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * JwtService Class
 *
 * Responsible for JWT token generation and validation.
 * Uses HMAC-SHA256 (HS256) signing with a configurable secret key.
 * Tokens include the user's email as the subject and roles as a custom claim.
 * Default expiry is 86400000ms (24 hours), configurable via jwt.expiration.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /* Method: getKey
     * Description: Builds the HMAC signing key from the configured secret string.
     * @return Key suitable for HS256 signing and verification
     */
    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /* Method: generateToken
     * Description: Generates a signed JWT token for the given user.
     *              The token contains the email as subject, roles as a claim,
     *              issued-at timestamp, and expiry timestamp.
     * @param email - the user's email, used as the JWT subject
     * @param roles - the set of roles to embed in the token
     * @return compact, URL-safe JWT string
     */
    public String generateToken(String email, Set<Role> roles) {
        return Jwts.builder()
                .setSubject(email)
                .claim("roles", roles.stream().map(Role::name).collect(Collectors.toList()))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /* Method: extractClaims
     * Description: Parses and returns all claims from a JWT token.
     * @param token - the compact JWT string
     * @return Claims payload from the token
     */
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /* Method: extractEmail
     * Description: Extracts the email (subject) from a JWT token.
     * @param token - the compact JWT string
     * @return the email address embedded in the token subject
     */
    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    /* Method: isValid
     * Description: Checks whether a JWT token is valid and not expired.
     * @param token - the compact JWT string
     * @return true if valid and not expired, false otherwise
     */
    public boolean isValid(String token) {
        try {
            return extractClaims(token).getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
