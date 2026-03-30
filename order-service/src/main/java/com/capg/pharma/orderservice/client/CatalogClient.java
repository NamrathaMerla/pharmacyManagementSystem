package com.capg.pharma.orderservice.client;

import com.capg.pharma.orderservice.dto.MedicineDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for the Catalog Service.
 *
 * <p>Used by the Order Service to fetch medicine details (name, price)
 * at order placement time for snapshot storage in order items.</p>
 */
@FeignClient(name = "catalog-service")
public interface CatalogClient {

    /**
     * Fetches a medicine by its ID from the catalog service.
     *
     * @param id the medicine's primary key
     * @return the medicine details as a DTO
     */
    @GetMapping("/api/catalog/medicines/{id}")
    MedicineDto getMedicineById(@PathVariable("id") Long id);
}
