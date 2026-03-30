package com.capg.pharma.authservice.dto;

import java.util.Set;

/**
 * Response DTO returned after a successful login.
 *
 * <p>The client should store the {@code token} and include it in subsequent
 * requests as {@code Authorization: Bearer <token>}.</p>
 */
public class LoginResponse {

    /** Signed JWT token. Valid for the configured expiration period (default 24h). */
    private String token;

    /** The authenticated user's display name. */
    private String name;

    /** The set of role names assigned to the user (e.g. {@code ["CUSTOMER"]}). */
    private Set<String> roles;

    /**
     * Constructs a LoginResponse with all fields.
     *
     * @param token the signed JWT token
     * @param name  the user's display name
     * @param roles the user's assigned roles
     */
    public LoginResponse(String token, String name, Set<String> roles) {
        this.token = token;
        this.name = name;
        this.roles = roles;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }
}
