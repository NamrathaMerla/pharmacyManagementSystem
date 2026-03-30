package com.capg.pharma.orderservice.controller;

import com.capg.pharma.orderservice.dto.OrderRequest;
import com.capg.pharma.orderservice.dto.OrderResponse;
import com.capg.pharma.orderservice.service.OrderService;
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
 * OrderController Class
 *
 * REST controller for order management endpoints.
 * Customers can place orders and view their own order history.
 * Admins can view all orders, update statuses, and retrieve revenue statistics.
 * Base path: /api/orders
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order placement and lifecycle management")
public class OrderController {

    private final OrderService orderService;

    /* Method: OrderController (constructor)
     * Description: Injects the OrderService dependency.
     * @param orderService - the service handling order business logic
     */
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /* Method: placeOrder
     * Description: Places a new order for the authenticated customer.
     *              The customer's email comes from the X-Auth-User header
     *              injected by the gateway after JWT validation.
     * @param req   - the order request with items and delivery address
     * @param email - the authenticated customer's email (from gateway header)
     * @return 201 Created with the placed order
     */
    @PostMapping
    @Operation(summary = "Place a new order")
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderRequest req,
            @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(req, email));
    }

    /* Method: getById
     * Description: Retrieves a single order by its primary key.
     * @param id - the order's primary key
     * @return 200 OK with the order, or 404 if not found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<OrderResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    /* Method: getByCustomer
     * Description: Retrieves all orders placed by a specific customer.
     * @param customerId - the customer's ID
     * @return 200 OK with the customer's order history
     */
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get orders by customer ID")
    public ResponseEntity<List<OrderResponse>> getByCustomer(@PathVariable("customerId") Long customerId) {
        return ResponseEntity.ok(orderService.getByCustomer(customerId));
    }

    /* Method: getAll
     * Description: Retrieves all orders in the system. Requires ADMIN role.
     * @return 200 OK with all orders
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all orders (Admin)")
    public ResponseEntity<List<OrderResponse>> getAll() {
        return ResponseEntity.ok(orderService.getAll());
    }

    /* Method: updateStatus
     * Description: Updates the status of an order. Requires ADMIN role.
     *              Valid statuses: PENDING, PAID, PACKED, SHIPPED, DELIVERED, CANCELLED.
     * @param id   - the order's primary key
     * @param body - request body containing the new status string
     * @return 200 OK with the updated order
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update order status (Admin)")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable("id") Long id,
                                                       @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(orderService.updateStatus(id, body.get("status")));
    }

    /* Method: getCount
     * Description: Returns the total count of all orders. Requires ADMIN role.
     * @return 200 OK with the order count
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get total order count (Admin)")
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok(orderService.getCount());
    }

    /* Method: getRevenue
     * Description: Returns total revenue from DELIVERED orders within a date range.
     *              Requires ADMIN role.
     * @param from - start date in ISO format (yyyy-MM-dd)
     * @param to   - end date in ISO format (yyyy-MM-dd)
     * @return 200 OK with revenue amount
     */
    @GetMapping("/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get revenue between dates (Admin)")
    public ResponseEntity<Map<String, Object>> getRevenue(@RequestParam String from,
                                                           @RequestParam String to) {
        return ResponseEntity.ok(Map.of("revenue", orderService.getRevenueBetween(from, to)));
    }
}
