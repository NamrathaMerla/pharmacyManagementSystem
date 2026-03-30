package com.capg.pharma.adminservice.service;

import com.capg.pharma.adminservice.client.CatalogClient;
import com.capg.pharma.adminservice.client.OrderClient;
import com.capg.pharma.adminservice.dto.*;
import com.capg.pharma.adminservice.entity.AuditLog;
import com.capg.pharma.adminservice.repository.AuditLogRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/*
 * AdminService Class
 *
 * Business logic service for admin operations.
 * Uses Resilience4j @CircuitBreaker and @Retry on all Feign calls to
 * catalog-service and order-service. If a downstream service is down,
 * the circuit opens and a safe fallback is returned instead of a timeout.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Service
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final CatalogClient catalogClient;
    private final OrderClient orderClient;
    private final AuditLogRepository auditLogRepo;

    /* Method: AdminService (constructor)
     * Description: Injects all required dependencies.
     * @param catalogClient - Feign client for catalog operations
     * @param orderClient   - Feign client for order operations
     * @param auditLogRepo  - repository for audit log persistence
     */
    public AdminService(CatalogClient catalogClient, OrderClient orderClient,
                        AuditLogRepository auditLogRepo) {
        this.catalogClient = catalogClient;
        this.orderClient = orderClient;
        this.auditLogRepo = auditLogRepo;
    }

    /* Method: getDashboard
     * Description: Builds the admin dashboard summary. Each downstream call is
     *              protected by a circuit breaker — if a service is down, the
     *              dashboard returns zeros for that metric instead of failing.
     * @return the dashboard summary DTO
     */
    @CircuitBreaker(name = "orderService", fallbackMethod = "getDashboardFallback")
    @Retry(name = "orderService")
    public DashboardResponse getDashboard() {
        long totalOrders = orderClient.getTotalOrderCount();
        long pendingRx = catalogClient.getPendingPrescriptions().size();
        long lowStock = catalogClient.getLowStockCount();

        String today = LocalDate.now().toString();
        String monthStart = LocalDate.now().withDayOfMonth(1).toString();
        Map<String, Object> revenueMap = orderClient.getRevenue(monthStart, today);
        BigDecimal revenue = revenueMap.get("revenue") instanceof BigDecimal bd
                ? bd : new BigDecimal(revenueMap.get("revenue").toString());

        return DashboardResponse.builder()
                .totalOrders(totalOrders)
                .pendingPrescriptions(pendingRx)
                .lowStockCount(lowStock)
                .monthlyRevenue(revenue)
                .build();
    }

    /* Method: getDashboardFallback
     * Description: Returns a zeroed-out dashboard when downstream services are unavailable.
     *              Better than showing an error on the admin dashboard.
     * @param t - the exception that triggered the fallback
     * @return DashboardResponse with all zeros
     */
    public DashboardResponse getDashboardFallback(Throwable t) {
        log.warn("[CIRCUIT BREAKER] Dashboard fallback triggered: {}", t.getMessage());
        return DashboardResponse.builder()
                .totalOrders(0L)
                .pendingPrescriptions(0L)
                .lowStockCount(0L)
                .monthlyRevenue(BigDecimal.ZERO)
                .build();
    }

    /* Method: addMedicine
     * Description: Adds a new medicine to the catalog and records the action.
     * @param req - the medicine creation request
     * @return the created medicine
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "catalogFallback")
    @Retry(name = "catalogService")
    public MedicineResponse addMedicine(MedicineRequest req) {
        MedicineResponse r = catalogClient.addMedicine(req);
        audit("ADD_MEDICINE", "Medicine", String.valueOf(r.getId()), "Added: " + req.getName());
        return r;
    }

    /* Method: updateMedicine
     * Description: Updates an existing medicine and records the action.
     * @param id  - the medicine's primary key
     * @param req - the update request
     * @return the updated medicine
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "catalogFallbackWithId")
    @Retry(name = "catalogService")
    public MedicineResponse updateMedicine(Long id, MedicineRequest req) {
        MedicineResponse r = catalogClient.updateMedicine(id, req);
        audit("UPDATE_MEDICINE", "Medicine", String.valueOf(id), "Updated: " + req.getName());
        return r;
    }

    /* Method: deleteMedicine
     * Description: Deletes a medicine from the catalog and records the action.
     * @param id - the medicine's primary key
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "deleteFallback")
    @Retry(name = "catalogService")
    public void deleteMedicine(Long id) {
        catalogClient.deleteMedicine(id);
        audit("DELETE_MEDICINE", "Medicine", String.valueOf(id), "Deleted medicine id=" + id);
    }

    /* Method: getPendingPrescriptions
     * Description: Retrieves all prescriptions awaiting admin review.
     * @return list of PENDING prescriptions, or empty list if catalog-service is down
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "emptyPrescriptionsFallback")
    @Retry(name = "catalogService")
    public List<PrescriptionResponse> getPendingPrescriptions() {
        return catalogClient.getPendingPrescriptions();
    }

    /* Method: approvePrescription
     * Description: Approves a prescription and records the action.
     * @param id - the prescription's primary key
     * @return the updated prescription
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "prescriptionFallback")
    @Retry(name = "catalogService")
    public PrescriptionResponse approvePrescription(Long id) {
        PrescriptionResponse r = catalogClient.approvePrescription(id);
        audit("APPROVE_PRESCRIPTION", "Prescription", String.valueOf(id), "Approved");
        return r;
    }

    /* Method: rejectPrescription
     * Description: Rejects a prescription with a reason and records the action.
     * @param id     - the prescription's primary key
     * @param reason - the rejection reason
     * @return the updated prescription
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "prescriptionRejectFallback")
    @Retry(name = "catalogService")
    public PrescriptionResponse rejectPrescription(Long id, String reason) {
        PrescriptionResponse r = catalogClient.rejectPrescription(id, Map.of("reason", reason));
        audit("REJECT_PRESCRIPTION", "Prescription", String.valueOf(id), "Rejected: " + reason);
        return r;
    }

    /* Method: getAllOrders
     * Description: Retrieves all orders in the system via order-service.
     * @return list of all orders, or empty list if order-service is down
     */
    @CircuitBreaker(name = "orderService", fallbackMethod = "emptyOrdersFallback")
    @Retry(name = "orderService")
    public List<OrderResponse> getAllOrders() {
        return orderClient.getAllOrders();
    }

    /* Method: updateOrderStatus
     * Description: Updates an order's status via order-service and records the action.
     * @param id     - the order's primary key
     * @param status - the new status string
     * @return the updated order
     */
    @CircuitBreaker(name = "orderService", fallbackMethod = "orderStatusFallback")
    @Retry(name = "orderService")
    public OrderResponse updateOrderStatus(Long id, String status) {
        OrderResponse r = orderClient.updateOrderStatus(id, Map.of("status", status));
        audit("UPDATE_ORDER_STATUS", "Order", String.valueOf(id), "Status -> " + status);
        return r;
    }

    // ── Fallback methods ──────────────────────────────────────────────────────

    /* Method: catalogFallback
     * Description: Fallback for catalog write operations when circuit is open.
     */
    public MedicineResponse catalogFallback(MedicineRequest req, Throwable t) {
        log.warn("[CIRCUIT BREAKER] catalog-service unavailable: {}", t.getMessage());
        throw new RuntimeException("Catalog service is currently unavailable. Please try again.");
    }

    /* Method: catalogFallbackWithId
     * Description: Fallback for catalog update operations when circuit is open.
     */
    public MedicineResponse catalogFallbackWithId(Long id, MedicineRequest req, Throwable t) {
        log.warn("[CIRCUIT BREAKER] catalog-service unavailable: {}", t.getMessage());
        throw new RuntimeException("Catalog service is currently unavailable. Please try again.");
    }

    /* Method: deleteFallback
     * Description: Fallback for delete operations when circuit is open.
     */
    public void deleteFallback(Long id, Throwable t) {
        log.warn("[CIRCUIT BREAKER] catalog-service unavailable: {}", t.getMessage());
        throw new RuntimeException("Catalog service is currently unavailable. Please try again.");
    }

    /* Method: emptyPrescriptionsFallback
     * Description: Returns empty list when catalog-service is down.
     */
    public List<PrescriptionResponse> emptyPrescriptionsFallback(Throwable t) {
        log.warn("[CIRCUIT BREAKER] catalog-service unavailable, returning empty prescriptions: {}", t.getMessage());
        return Collections.emptyList();
    }

    /* Method: prescriptionFallback
     * Description: Fallback for prescription approve when circuit is open.
     */
    public PrescriptionResponse prescriptionFallback(Long id, Throwable t) {
        log.warn("[CIRCUIT BREAKER] catalog-service unavailable: {}", t.getMessage());
        throw new RuntimeException("Catalog service is currently unavailable. Please try again.");
    }

    /* Method: prescriptionRejectFallback
     * Description: Fallback for prescription reject when circuit is open.
     */
    public PrescriptionResponse prescriptionRejectFallback(Long id, String reason, Throwable t) {
        log.warn("[CIRCUIT BREAKER] catalog-service unavailable: {}", t.getMessage());
        throw new RuntimeException("Catalog service is currently unavailable. Please try again.");
    }

    /* Method: emptyOrdersFallback
     * Description: Returns empty list when order-service is down.
     */
    public List<OrderResponse> emptyOrdersFallback(Throwable t) {
        log.warn("[CIRCUIT BREAKER] order-service unavailable, returning empty orders: {}", t.getMessage());
        return Collections.emptyList();
    }

    /* Method: orderStatusFallback
     * Description: Fallback for order status update when circuit is open.
     */
    public OrderResponse orderStatusFallback(Long id, String status, Throwable t) {
        log.warn("[CIRCUIT BREAKER] order-service unavailable: {}", t.getMessage());
        throw new RuntimeException("Order service is currently unavailable. Please try again.");
    }

    /* Method: audit
     * Description: Records an admin action in the audit log.
     * @param action   - the action code (e.g. ADD_MEDICINE)
     * @param entity   - the entity type affected
     * @param targetId - the ID of the affected entity
     * @param details  - human-readable description
     */
    private void audit(String action, String entity, String targetId, String details) {
        String admin = SecurityContextHolder.getContext().getAuthentication().getName();
        auditLogRepo.save(AuditLog.builder()
                .adminEmail(admin).action(action)
                .targetEntity(entity).targetId(targetId).details(details)
                .build());
    }
}
