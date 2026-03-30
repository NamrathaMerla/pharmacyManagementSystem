package com.capg.pharma.catalogservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/*
 * CatalogServiceApplication Class
 *
 * Entry point for the Catalog Service.
 * Manages the medicine catalog including categories, medicines,
 * and prescription uploads. Exposes REST APIs consumed by customers
 * (browse/search), admins (CRUD), and the order-service (price lookup).
 * Runs on port 9092. Database: catalog_db.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class CatalogServiceApplication {

    /* Method: main
     * Description: Bootstraps the Catalog Service Spring application.
     * @param args - command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(CatalogServiceApplication.class, args);
    }
}
