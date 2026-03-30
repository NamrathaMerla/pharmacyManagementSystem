package com.capg.pharma.adminservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/*
 * AdminServiceApplication Class
 *
 * Entry point for the Admin Service.
 * Acts as an orchestrator for admin operations — delegates data operations
 * to catalog-service and order-service via Feign clients, and maintains
 * an audit log of all admin actions in its own database.
 * All endpoints require ADMIN role.
 * Runs on port 9094. Database: admin_db.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class AdminServiceApplication {

    /* Method: main
     * Description: Bootstraps the Admin Service Spring application.
     * @param args - command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(AdminServiceApplication.class, args);
    }
}
