package com.capg.pharma.authservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.capg.pharma.authservice.dto.LoginRequest;
import com.capg.pharma.authservice.dto.LoginResponse;
import com.capg.pharma.authservice.dto.SignupRequest;
import com.capg.pharma.authservice.exception.GlobalExceptionHandler;
import com.capg.pharma.authservice.exception.InvalidCredentialsException;
import com.capg.pharma.authservice.exception.UserAlreadyExistsException;
import com.capg.pharma.authservice.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/*
 * AuthControllerTest Class
 *
 * Unit tests for AuthController using MockMvc.
 * Spring Security auto-configuration is excluded so tests focus purely
 * on controller logic without needing JWT tokens or CSRF handling.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@WebMvcTest(
    controllers = AuthController.class,
    excludeAutoConfiguration = SecurityAutoConfiguration.class
)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean AuthService authService;

    /* Method: signup_returns201OnSuccess
     * Description: Valid signup request should return 201 Created.
     */
    @Test
    void signup_returns201OnSuccess() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setName("Test User");
        req.setEmail("test@example.com");
        req.setPassword("password123");

        when(authService.signup(any())).thenReturn("User registered successfully");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully"));
    }

    /* Method: signup_returns409WhenEmailExists
     * Description: Duplicate email should return 409 Conflict.
     */
    @Test
    void signup_returns409WhenEmailExists() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setName("Test");
        req.setEmail("test@example.com");
        req.setPassword("password123");

        when(authService.signup(any())).thenThrow(
                new UserAlreadyExistsException("Email already registered: test@example.com"));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered: test@example.com"));
    }

    /* Method: signup_returns400WhenInvalidEmail
     * Description: Invalid email format should return 400 with fieldErrors.
     */
    @Test
    void signup_returns400WhenInvalidEmail() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setName("Test");
        req.setEmail("not-an-email");
        req.setPassword("password123");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    /* Method: login_returns200WithToken
     * Description: Valid credentials should return 200 with JWT token.
     */
    @Test
    void login_returns200WithToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@example.com");
        req.setPassword("password123");

        LoginResponse response = new LoginResponse("jwt-token", "Test User", Set.of("CUSTOMER"));
        when(authService.login(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.name").value("Test User"));
    }

    /* Method: login_returns401WhenInvalidCredentials
     * Description: Wrong password should return 401 Unauthorized.
     */
    @Test
    void login_returns401WhenInvalidCredentials() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@example.com");
        req.setPassword("wrongpass");

        when(authService.login(any())).thenThrow(
                new InvalidCredentialsException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    /* Method: login_returns400WhenBlankEmail
     * Description: Blank email should return 400 Bad Request.
     */
    @Test
    void login_returns400WhenBlankEmail() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("");
        req.setPassword("password");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}
