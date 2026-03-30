package com.capg.pharma.adminservice.controller;

import com.capg.pharma.adminservice.dto.*;
import com.capg.pharma.adminservice.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/*
 * AdminController Class
 *
 * REST controller for admin management endpoints.
 * All endpoints require ADMIN role. Delegates operations to downstream
 * services via AdminService and records all write actions in the audit log.
 * Base path: /api/admin
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin dashboard, medicine management, prescription review, order management")
public class AdminController {

    private final AdminService adminService;

    /* Method: AdminController (constructor)
     * Description: Injects the AdminService dependency.
     * @param adminService - the service handling admin business logic
     */
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /* Method: getDashboard
     * Description: Returns the admin dashboard summary including total orders,
     *              pending prescriptions, low-stock count, and monthly revenue.
     * @return 200 OK with the dashboard data
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard summary")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    /* Method: addMedicine
     * Description: Adds a new medicine to the catalog via catalog-service.
     *              The action is recorded in the audit log.
     * @param req - the medicine creation request
     * @return 201 Created with the created medicine
     */
    @PostMapping("/medicines")
    @Operation(summary = "Add a new medicine")
    public ResponseEntity<MedicineResponse> addMedicine(@Valid @RequestBody MedicineRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addMedicine(req));
    }

    /* Method: updateMedicine
     * Description: Updates an existing medicine via catalog-service.
     *              The action is recorded in the audit log.
     * @param id  - the medicine's primary key
     * @param req - the update request
     * @return 200 OK with the updated medicine
     */
    @PutMapping("/medicines/{id}")
    @Operation(summary = "Update a medicine")
    public ResponseEntity<MedicineResponse> updateMedicine(@PathVariable Long id,
                                                            @Valid @RequestBody MedicineRequest req) {
        return ResponseEntity.ok(adminService.updateMedicine(id, req));
    }

    /* Method: deleteMedicine
     * Description: Deletes a medicine from the catalog via catalog-service.
     *              The action is recorded in the audit log.
     * @param id - the medicine's primary key
     * @return 204 No Content
     */
    @DeleteMapping("/medicines/{id}")
    @Operation(summary = "Delete a medicine")
    public ResponseEntity<Void> deleteMedicine(@PathVariable Long id) {
        adminService.deleteMedicine(id);
        return ResponseEntity.noContent().build();
    }

    /* Method: getPendingPrescriptions
     * Description: Returns all prescriptions awaiting admin review.
     * @return 200 OK with list of PENDING prescriptions
     */
    @GetMapping("/prescriptions/pending")
    @Operation(summary = "Get pending prescriptions")
    public ResponseEntity<List<PrescriptionResponse>> getPendingPrescriptions() {
        return ResponseEntity.ok(adminService.getPendingPrescriptions());
    }

    /* Method: approvePrescription
     * Description: Approves a prescription via catalog-service.
     *              The action is recorded in the audit log.
     * @param id - the prescription's primary key
     * @return 200 OK with the updated prescription
     */
    @PutMapping("/prescriptions/{id}/approve")
    @Operation(summary = "Approve a prescription")
    public ResponseEntity<PrescriptionResponse> approvePrescription(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.approvePrescription(id));
    }

    /* Method: rejectPrescription
     * Description: Rejects a prescription with a reason via catalog-service.
     *              The action is recorded in the audit log.
     * @param id   - the prescription's primary key
     * @param body - request body containing the rejection reason
     * @return 200 OK with the updated prescription
     */
    @PutMapping("/prescriptions/{id}/reject")
    @Operation(summary = "Reject a prescription")
    public ResponseEntity<PrescriptionResponse> rejectPrescription(@PathVariable Long id,
                                                                     @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(adminService.rejectPrescription(id, body.get("reason")));
    }

    /* Method: getAllOrders
     * Description: Returns all orders in the system via order-service.
     * @return 200 OK with all orders
     */
    @GetMapping("/orders")
    @Operation(summary = "Get all orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    /* Method: updateOrderStatus
     * Description: Updates the status of an order via order-service.
     *              The action is recorded in the audit log.
     * @param id   - the order's primary key
     * @param body - request body containing the new status
     * @return 200 OK with the updated order
     */
    @PutMapping("/orders/{id}/status")
    @Operation(summary = "Update order status")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long id,
                                                            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(adminService.updateOrderStatus(id, body.get("status")));
    }
}
