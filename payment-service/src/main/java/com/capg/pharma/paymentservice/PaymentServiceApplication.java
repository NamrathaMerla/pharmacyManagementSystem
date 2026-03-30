package com.capg.pharma.paymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/*
 * PaymentServiceApplication Class
 *
 * Entry point for the Payment Service.
 * Handles payment processing and transaction record keeping.
 * Generates transaction IDs and stores payment status per order.
 * Runs on port 9095. Database: payment_db.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class PaymentServiceApplication {

    /* Method: main
     * Description: Bootstraps the Payment Service Spring application.
     * @param args - command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
