package com.capg.pharma.catalogservice.controller;

import com.capg.pharma.catalogservice.dto.MedicineRequest;
import com.capg.pharma.catalogservice.dto.MedicineResponse;
import com.capg.pharma.catalogservice.service.MedicineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * MedicineController Class
 *
 * REST controller for medicine catalog endpoints.
 * Read operations (GET) are publicly accessible without a token.
 * Write operations (POST, PUT, DELETE) require ADMIN role.
 * Base path: /api/catalog/medicines
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestController
@RequestMapping("/api/catalog/medicines")
@Tag(name = "Medicines", description = "Medicine catalog management")
public class MedicineController {

    private final MedicineService medicineService;

    /* Method: MedicineController (constructor)
     * Description: Injects the MedicineService dependency.
     * @param medicineService - the service handling medicine business logic
     */
    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    /* Method: getAll
     * Description: Returns all medicines in the catalog. No authentication needed.
     * @return 200 OK with list of all medicines
     */
    @GetMapping
    @Operation(summary = "Get all medicines")
    public ResponseEntity<List<MedicineResponse>> getAll() {
        return ResponseEntity.ok(medicineService.getAll());
    }

    /* Method: getById
     * Description: Returns a single medicine by its ID. No authentication needed.
     * @param id - the medicine's primary key
     * @return 200 OK with the medicine, or 404 if not found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get medicine by ID")
    public ResponseEntity<MedicineResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(medicineService.getById(id));
    }

    /* Method: search
     * Description: Searches medicines by name using a case-insensitive partial match.
     * @param name - the search term
     * @return 200 OK with list of matching medicines
     */
    @GetMapping("/search")
    @Operation(summary = "Search medicines by name")
    public ResponseEntity<List<MedicineResponse>> search(@RequestParam String name) {
        return ResponseEntity.ok(medicineService.search(name));
    }

    /* Method: getLowStockCount
     * Description: Returns the count of medicines with stock at or below 10 units.
     *              Requires ADMIN role.
     * @return 200 OK with the low-stock count
     */
    @GetMapping("/low-stock-count")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get low stock medicine count (Admin)")
    public ResponseEntity<Long> getLowStockCount() {
        return ResponseEntity.ok(medicineService.getLowStockCount());
    }

    /* Method: create
     * Description: Creates a new medicine in the catalog. Requires ADMIN role.
     * @param req - the medicine creation request
     * @return 201 Created with the created medicine
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add a new medicine (Admin)")
    public ResponseEntity<MedicineResponse> create(@Valid @RequestBody MedicineRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicineService.create(req));
    }

    /* Method: update
     * Description: Updates an existing medicine's details. Requires ADMIN role.
     * @param id  - the medicine's primary key
     * @param req - the update request
     * @return 200 OK with the updated medicine
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a medicine (Admin)")
    public ResponseEntity<MedicineResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody MedicineRequest req) {
        return ResponseEntity.ok(medicineService.update(id, req));
    }

    /* Method: delete
     * Description: Deletes a medicine from the catalog. Requires ADMIN role.
     * @param id - the medicine's primary key
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a medicine (Admin)")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        medicineService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
