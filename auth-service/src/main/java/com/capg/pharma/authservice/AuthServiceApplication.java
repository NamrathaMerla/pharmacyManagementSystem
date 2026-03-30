package com.capg.pharma.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/*
 * AuthServiceApplication
 *
 * Entry point for the Authentication Service.
 * Handles user registration, login, and JWT token issuance.
 * This is the only service that issues tokens — all others only validate them.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {

    /* Method: main
     * Description: Bootstraps the Auth Service Spring application.
     * @param args - command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
