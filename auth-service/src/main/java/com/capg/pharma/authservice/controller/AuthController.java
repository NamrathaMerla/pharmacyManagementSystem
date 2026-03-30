package com.capg.pharma.authservice.controller;

import com.capg.pharma.authservice.dto.LoginRequest;
import com.capg.pharma.authservice.dto.LoginResponse;
import com.capg.pharma.authservice.dto.SignupRequest;
import com.capg.pharma.authservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/*
 * AuthController Class
 *
 * REST controller that exposes public endpoints for user registration and login.
 * No JWT token is required to call these endpoints.
 * Base path: /api/auth
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User registration and login endpoints")
public class AuthController {

    private final AuthService authService;

    /* Method: AuthController (constructor)
     * Description: Injects the AuthService dependency.
     * @param authService - the service handling signup and login logic
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /* Method: signup
     * Description: Registers a new user account.
     *              Validates the request, checks for duplicate emails,
     *              and persists the user with a BCrypt-hashed password.
     *              Defaults to CUSTOMER role if none is specified.
     * @param req - signup request with name, email, password, and optional roles
     * @return 201 Created with a success message
     */
    @PostMapping("/signup")
    @Operation(summary = "Register a new user", description = "Creates a new user account. Defaults to CUSTOMER role.")
    public ResponseEntity<String> signup(@Valid @RequestBody SignupRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(req));
    }

    /* Method: login
     * Description: Authenticates a user and returns a signed JWT token.
     *              The token is valid for 24 hours and should be sent as
     *              Authorization: Bearer <token> on subsequent requests.
     * @param req - login request with email and password
     * @return 200 OK with LoginResponse containing the JWT token
     */
    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token", description = "Authenticates credentials and returns a signed JWT.")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}
