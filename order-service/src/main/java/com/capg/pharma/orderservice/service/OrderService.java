package com.capg.pharma.orderservice.service;

import com.capg.pharma.orderservice.client.CatalogClient;
import com.capg.pharma.orderservice.client.PaymentClient;
import com.capg.pharma.orderservice.messaging.NotificationPublisher;
import com.capg.pharma.orderservice.dto.*;
import com.capg.pharma.orderservice.entity.Order;
import com.capg.pharma.orderservice.entity.OrderItem;
import com.capg.pharma.orderservice.exception.InvalidOrderStatusException;
import com.capg.pharma.orderservice.exception.OrderNotFoundException;
import com.capg.pharma.orderservice.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/*
 * OrderService Class
 *
 * Business logic service for order management.
 * Uses Resilience4j @CircuitBreaker and @Retry on Feign calls to
 * catalog-service and payment-service. If those services are down,
 * the circuit breaker opens and a fallback response is returned
 * instead of letting the caller wait for timeouts.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepo;
    private final CatalogClient catalogClient;
    private final PaymentClient paymentClient;
    private final NotificationPublisher notificationPublisher;

    /* Method: OrderService (constructor)
     * Description: Injects all required dependencies.
     * @param orderRepo             - repository for order persistence
     * @param catalogClient         - Feign client for medicine price lookup
     * @param paymentClient         - Feign client for payment processing
     * @param notificationPublisher - RabbitMQ publisher for order events
     */
    public OrderService(OrderRepository orderRepo, CatalogClient catalogClient,
                        PaymentClient paymentClient, NotificationPublisher notificationPublisher) {
        this.orderRepo = orderRepo;
        this.catalogClient = catalogClient;
        this.paymentClient = paymentClient;
        this.notificationPublisher = notificationPublisher;
    }

    /* Method: placeOrder
     * Description: Places a new order. Fetches medicine details from catalog-service
     *              with circuit breaker protection. If catalog-service is down,
     *              the fallback throws a ServiceUnavailableException immediately
     *              instead of waiting for a timeout.
     * @param req           - the order request with items and delivery address
     * @param customerEmail - the authenticated customer's email
     * @return the created order as a response DTO
     */
    @Transactional
    @CircuitBreaker(name = "catalogService", fallbackMethod = "placeOrderFallback")
    @Retry(name = "catalogService")
    public OrderResponse placeOrder(OrderRequest req, String customerEmail) {
        Order order = new Order();
        order.setCustomerId(req.getCustomerId());
        order.setCustomerEmail(customerEmail);
        order.setDeliveryAddress(req.getDeliveryAddress());

        BigDecimal total = BigDecimal.ZERO;
        for (OrderRequest.OrderItemRequest itemReq : req.getItems()) {
            MedicineDto medicine = catalogClient.getMedicineById(itemReq.getMedicineId());
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setMedicineId(medicine.getId());
            item.setMedicineName(medicine.getName());
            item.setQuantity(itemReq.getQuantity());
            item.setUnitPrice(medicine.getPrice());
            order.getItems().add(item);
            total = total.add(medicine.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }
        order.setTotalAmount(total);
        Order saved = orderRepo.save(order);

        try {
            notificationPublisher.publish(new NotificationRequest(
                    customerEmail,
                    "Order Placed - #" + saved.getId(),
                    "Your order #" + saved.getId() + " has been placed. Total: Rs." + saved.getTotalAmount(),
                    "ORDER_PLACED"
            ));
        } catch (Exception ignored) { /* non-critical */ }

        return toResponse(saved);
    }

    /* Method: placeOrderFallback
     * Description: Called by Resilience4j when the circuit is open or all retries
     *              are exhausted for catalog-service. Returns a clear error instead
     *              of a confusing timeout or stack trace.
     * @param req           - the original order request
     * @param customerEmail - the customer's email
     * @param t             - the exception that triggered the fallback
     * @return never returns — throws ServiceUnavailableException
     */
    public OrderResponse placeOrderFallback(OrderRequest req, String customerEmail, Throwable t) {
        log.warn("[CIRCUIT BREAKER] catalog-service unavailable: {}", t.getMessage());
        throw new RuntimeException("Catalog service is currently unavailable. Please try again in a moment.");
    }

    /* Method: getById
     * Description: Retrieves a single order by its primary key.
     * @param id - the order's primary key
     * @return the order as a response DTO
     * @throws OrderNotFoundException if no order exists with the given ID
     */
    public OrderResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    /* Method: getByCustomer
     * Description: Retrieves all orders placed by a specific customer.
     * @param customerId - the customer's ID
     * @return list of orders for that customer
     */
    public List<OrderResponse> getByCustomer(Long customerId) {
        return orderRepo.findByCustomerId(customerId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    /* Method: getAll
     * Description: Retrieves all orders in the system. Intended for admin use.
     * @return list of all orders
     */
    public List<OrderResponse> getAll() {
        return orderRepo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    /* Method: updateStatus
     * Description: Updates the status of an order.
     *              Valid values: PENDING, PAID, PACKED, SHIPPED, DELIVERED, CANCELLED.
     * @param id     - the order's primary key
     * @param status - the new status string
     * @return the updated order as a response DTO
     * @throws OrderNotFoundException      if no order exists with the given ID
     * @throws InvalidOrderStatusException if the status string is not a valid enum value
     */
    public OrderResponse updateStatus(Long id, String status) {
        Order order = findOrThrow(id);
        try {
            order.setStatus(Order.OrderStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new InvalidOrderStatusException("Invalid order status: " + status +
                    ". Valid values: PENDING, PAID, PACKED, SHIPPED, DELIVERED, CANCELLED");
        }
        return toResponse(orderRepo.save(order));
    }

    /* Method: getCount
     * Description: Returns the total count of all orders in the system.
     * @return total order count
     */
    public long getCount() {
        return orderRepo.count();
    }

    /* Method: getRevenueBetween
     * Description: Calculates total revenue from DELIVERED orders within a date range.
     * @param from - start date string in ISO format (yyyy-MM-dd)
     * @param to   - end date string in ISO format (yyyy-MM-dd)
     * @return total revenue as BigDecimal
     */
    public BigDecimal getRevenueBetween(String from, String to) {
        LocalDateTime fromDt = LocalDate.parse(from).atStartOfDay();
        LocalDateTime toDt = LocalDate.parse(to).atTime(23, 59, 59);
        return orderRepo.sumRevenueBetween(fromDt, toDt);
    }

    /* Method: findOrThrow
     * Description: Finds an order by ID or throws OrderNotFoundException.
     * @param id - the order's primary key
     * @return the order entity
     * @throws OrderNotFoundException if not found
     */
    private Order findOrThrow(Long id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
    }

    /* Method: toResponse
     * Description: Converts an Order entity to an OrderResponse DTO including all line items.
     * @param o - the order entity
     * @return the response DTO
     */
    private OrderResponse toResponse(Order o) {
        OrderResponse r = new OrderResponse();
        r.setId(o.getId());
        r.setCustomerId(o.getCustomerId());
        r.setCustomerEmail(o.getCustomerEmail());
        r.setStatus(o.getStatus().name());
        r.setTotalAmount(o.getTotalAmount());
        r.setDeliveryAddress(o.getDeliveryAddress());
        r.setCreatedAt(o.getCreatedAt());
        r.setItems(o.getItems().stream().map(i -> {
            OrderResponse.ItemDto d = new OrderResponse.ItemDto();
            d.setMedicineId(i.getMedicineId());
            d.setMedicineName(i.getMedicineName());
            d.setQuantity(i.getQuantity());
            d.setUnitPrice(i.getUnitPrice());
            return d;
        }).collect(Collectors.toList()));
        return r;
    }
}
