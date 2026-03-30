package com.capg.pharma.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/*
 * NotificationServiceApplication Class
 *
 * Entry point for the Notification Service.
 * Listens for notification events from RabbitMQ and processes them.
 * Currently logs them — can be extended to send emails, SMS, or push notifications.
 * Also exposes a REST endpoint for direct notification delivery.
 * Runs on port 9096. No database required.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

    /* Method: main
     * Description: Bootstraps the Notification Service Spring application.
     * @param args - command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
