package com.capg.pharma.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/*
 * OrderServiceApplication Class
 *
 * Entry point for the Order Service.
 * Manages the full order lifecycle: placement, status tracking, and revenue reporting.
 * Communicates with catalog-service via Feign for medicine prices and publishes
 * ORDER_PLACED events to RabbitMQ for async notification delivery.
 * Runs on port 9093. Database: order_db.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class OrderServiceApplication {

    /* Method: main
     * Description: Bootstraps the Order Service Spring application.
     * @param args - command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
