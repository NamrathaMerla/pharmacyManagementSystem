# Pharma Microservices — Postman Testing Guide
**Created By: Namratha**

All requests go through the **API Gateway** at `http://localhost:8888`.

---

## Base URL

```
http://localhost:8888
```

---

## How Authentication Works

1. Register → Login → get a **JWT token**
2. Add to every protected request:
   ```
   Authorization: Bearer <your_token>
   ```

---

## STEP 1 — Register Admin User

**POST** `http://localhost:8888/api/auth/signup`

```json
{
  "name": "Admin User",
  "email": "admin@pharmacy.com",
  "password": "admin123",
  "roles": ["ADMIN"]
}
```
Response `201`: `User registered successfully`

---

## STEP 2 — Register Customer User

**POST** `http://localhost:8888/api/auth/signup`

```json
{
  "name": "John Customer",
  "email": "john@example.com",
  "password": "customer123",
  "roles": ["CUSTOMER"]
}
```

---

## STEP 3 — Login as Admin

**POST** `http://localhost:8888/api/auth/login`

```json
{ "email": "admin@pharmacy.com", "password": "admin123" }
```

Response:
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9...", "name": "Admin User", "roles": ["ADMIN"] }
```
> Save as `ADMIN_TOKEN`

---

## STEP 4 — Login as Customer

**POST** `http://localhost:8888/api/auth/login`

```json
{ "email": "john@example.com", "password": "customer123" }
```
> Save as `CUSTOMER_TOKEN`

---

## STEP 5 — Add Medicines (Admin)

**POST** `http://localhost:8888/api/catalog/medicines`
`Authorization: Bearer <ADMIN_TOKEN>`

```json
{
  "name": "Paracetamol 500mg",
  "description": "Pain reliever and fever reducer",
  "price": 25.00,
  "stockQuantity": 200,
  "requiresPrescription": false,
  "expiryDate": "2027-12-31",
  "categoryId": null
}
```

Add more:
```json
{ "name": "Amoxicillin 250mg", "price": 85.50, "stockQuantity": 50, "requiresPrescription": true, "expiryDate": "2026-06-30", "categoryId": null }
```
```json
{ "name": "Vitamin C 1000mg", "price": 120.00, "stockQuantity": 300, "requiresPrescription": false, "expiryDate": "2028-01-01", "categoryId": null }
```

---

## STEP 6 — Browse Medicines (Public)

**GET** `http://localhost:8888/api/catalog/medicines` — no token needed

**GET** `http://localhost:8888/api/catalog/medicines/1`

**GET** `http://localhost:8888/api/catalog/medicines/search?name=para`

---

## STEP 7 — Update a Medicine (Admin)

**PUT** `http://localhost:8888/api/catalog/medicines/1`
`Authorization: Bearer <ADMIN_TOKEN>`

```json
{
  "name": "Paracetamol 500mg",
  "description": "Updated description",
  "price": 30.00,
  "stockQuantity": 180,
  "requiresPrescription": false,
  "expiryDate": "2027-12-31",
  "categoryId": null
}
```

---

## STEP 8 — Upload Prescription (Customer)

**POST** `http://localhost:8888/api/catalog/prescriptions/upload`
`Authorization: Bearer <CUSTOMER_TOKEN>`

```json
{
  "customerId": "1",
  "imageUrl": "https://example.com/prescriptions/rx_john_001.jpg"
}
```

---

## STEP 9 — View My Prescriptions

**GET** `http://localhost:8888/api/catalog/prescriptions/my?customerId=1`
`Authorization: Bearer <CUSTOMER_TOKEN>`

---

## STEP 10 — Approve / Reject Prescription (Admin)

**PUT** `http://localhost:8888/api/catalog/prescriptions/1/approve`
`Authorization: Bearer <ADMIN_TOKEN>`

**PUT** `http://localhost:8888/api/catalog/prescriptions/1/reject`
`Authorization: Bearer <ADMIN_TOKEN>`
```json
{ "reason": "Prescription is expired or illegible" }
```

---

## STEP 11 — Place an Order (Customer)

**POST** `http://localhost:8888/api/orders`
`Authorization: Bearer <CUSTOMER_TOKEN>`

```json
{
  "customerId": 1,
  "deliveryAddress": "123 Main Street, Hyderabad",
  "items": [
    { "medicineId": 1, "quantity": 2 },
    { "medicineId": 3, "quantity": 1 }
  ]
}
```

Response `201`:
```json
{
  "id": 1,
  "status": "PENDING",
  "totalAmount": 170.00,
  "items": [...]
}
```

> RabbitMQ publishes ORDER_PLACED → notification-service sends email to customer.

> **Resilience4j**: If catalog-service is down, you get:
> `"Catalog service is currently unavailable. Please try again in a moment."`
> instead of a timeout. The circuit opens after 5 failures and retries 3 times first.

---

## STEP 12 — Process Payment

**POST** `http://localhost:8888/api/payments/process`
`Authorization: Bearer <CUSTOMER_TOKEN>`

```json
{
  "orderId": 1,
  "customerId": 1,
  "amount": 170.00,
  "paymentMethod": "UPI"
}
```

Response:
```json
{
  "paymentId": 1,
  "status": "SUCCESS",
  "transactionId": "TXN-A1B2C3D4"
}
```

---

## STEP 13 — Get Payment by Order

**GET** `http://localhost:8888/api/payments/order/1`
`Authorization: Bearer <CUSTOMER_TOKEN>`

---

## STEP 14 — Admin Dashboard

**GET** `http://localhost:8888/api/admin/dashboard`
`Authorization: Bearer <ADMIN_TOKEN>`

Response:
```json
{
  "totalOrders": 1,
  "pendingPrescriptions": 0,
  "lowStockCount": 0,
  "monthlyRevenue": 170.00
}
```

> **Resilience4j**: If order-service or catalog-service is down, the dashboard
> returns `{ "totalOrders": 0, "pendingPrescriptions": 0, ... }` instead of 503.
> The circuit breaker fallback kicks in after 5 failures.

---

## STEP 15 — Admin: Manage Medicines via Admin Service

**POST** `http://localhost:8888/api/admin/medicines`
`Authorization: Bearer <ADMIN_TOKEN>`
```json
{ "name": "Ibuprofen 400mg", "price": 45.00, "stockQuantity": 150, "requiresPrescription": false, "expiryDate": "2027-09-30", "categoryId": null }
```

**PUT** `http://localhost:8888/api/admin/medicines/1`
`Authorization: Bearer <ADMIN_TOKEN>`
```json
{ "name": "Paracetamol 500mg", "price": 28.00, "stockQuantity": 250, "requiresPrescription": false, "expiryDate": "2027-12-31", "categoryId": null }
```

**DELETE** `http://localhost:8888/api/admin/medicines/4`
`Authorization: Bearer <ADMIN_TOKEN>`
Response `204 No Content`

---

## STEP 16 — Admin: Update Order Status

**PUT** `http://localhost:8888/api/admin/orders/1/status`
`Authorization: Bearer <ADMIN_TOKEN>`

```json
{ "status": "SHIPPED" }
```

Valid values: `PENDING` → `PAID` → `PACKED` → `SHIPPED` → `DELIVERED` → `CANCELLED`

---

## STEP 17 — Send Notification (direct HTTP)

**POST** `http://localhost:8888/api/notifications/send`
`Authorization: Bearer <ADMIN_TOKEN>`

```json
{
  "recipientEmail": "john@example.com",
  "subject": "Your order has been shipped",
  "message": "Order #1 is on its way. Expected delivery in 2-3 days.",
  "type": "ORDER_SHIPPED"
}
```

> This sends a real email via Gmail SMTP to the recipient address.

---

## STEP 18 — Revenue Report

**GET** `http://localhost:8888/api/orders/revenue?from=2026-01-01&to=2026-12-31`
`Authorization: Bearer <ADMIN_TOKEN>`

---

## Resilience4j — Circuit Breaker Behaviour

Resilience4j is active on **order-service** (catalog calls) and **admin-service** (catalog + order calls).

| Scenario | What happens |
|----------|-------------|
| catalog-service is down, place order | Retries 3x with 500ms gap, then returns `"Catalog service is currently unavailable"` |
| order-service is down, admin dashboard | Returns zeroed dashboard `{ totalOrders: 0, ... }` instead of 503 |
| 5+ failures in 10 calls | Circuit OPENS — fallback fires immediately for 10 seconds |
| After 10 seconds | Circuit goes HALF-OPEN — allows 2 test calls |
| Test calls succeed | Circuit CLOSES — normal operation resumes |

**Check circuit breaker state:**
```
GET http://localhost:9093/actuator/health   (order-service)
GET http://localhost:9094/actuator/health   (admin-service)
```
Look for `circuitBreakers` → state: `CLOSED` / `OPEN` / `HALF_OPEN`

---

## Quick Reference — All Endpoints

| Method | URL | Auth | Role |
|--------|-----|------|------|
| POST | `/api/auth/signup` | None | — |
| POST | `/api/auth/login` | None | — |
| GET | `/api/catalog/medicines` | None | — |
| GET | `/api/catalog/medicines/{id}` | None | — |
| GET | `/api/catalog/medicines/search?name=` | None | — |
| POST | `/api/catalog/medicines` | Bearer | ADMIN |
| PUT | `/api/catalog/medicines/{id}` | Bearer | ADMIN |
| DELETE | `/api/catalog/medicines/{id}` | Bearer | ADMIN |
| GET | `/api/catalog/medicines/low-stock-count` | Bearer | ADMIN |
| POST | `/api/catalog/prescriptions/upload` | Bearer | CUSTOMER |
| GET | `/api/catalog/prescriptions/my?customerId=` | Bearer | CUSTOMER |
| GET | `/api/catalog/prescriptions/pending` | Bearer | ADMIN |
| PUT | `/api/catalog/prescriptions/{id}/approve` | Bearer | ADMIN |
| PUT | `/api/catalog/prescriptions/{id}/reject` | Bearer | ADMIN |
| POST | `/api/orders` | Bearer | CUSTOMER |
| GET | `/api/orders/{id}` | Bearer | ANY |
| GET | `/api/orders/customer/{customerId}` | Bearer | ANY |
| GET | `/api/orders` | Bearer | ADMIN |
| PUT | `/api/orders/{id}/status` | Bearer | ADMIN |
| GET | `/api/orders/count` | Bearer | ADMIN |
| GET | `/api/orders/revenue?from=&to=` | Bearer | ADMIN |
| POST | `/api/payments/process` | Bearer | ANY |
| GET | `/api/payments/order/{orderId}` | Bearer | ANY |
| GET | `/api/admin/dashboard` | Bearer | ADMIN |
| POST | `/api/admin/medicines` | Bearer | ADMIN |
| PUT | `/api/admin/medicines/{id}` | Bearer | ADMIN |
| DELETE | `/api/admin/medicines/{id}` | Bearer | ADMIN |
| GET | `/api/admin/prescriptions/pending` | Bearer | ADMIN |
| PUT | `/api/admin/prescriptions/{id}/approve` | Bearer | ADMIN |
| PUT | `/api/admin/prescriptions/{id}/reject` | Bearer | ADMIN |
| GET | `/api/admin/orders` | Bearer | ADMIN |
| PUT | `/api/admin/orders/{id}/status` | Bearer | ADMIN |
| POST | `/api/notifications/send` | Bearer | ANY |

---

## Postman Setup Tips

1. Create Collection variables: `BASE_URL`, `ADMIN_TOKEN`, `CUSTOMER_TOKEN`
2. After login, copy token → paste into variable
3. In each request: Authorization tab → Bearer Token → `{{ADMIN_TOKEN}}`

---

## Service URLs

| Service | URL |
|---------|-----|
| Eureka Dashboard | http://localhost:8761 |
| RabbitMQ Management | http://localhost:15672 (guest/guest) |
| Zipkin Traces | http://localhost:9411 |
| Swagger UI (aggregated) | http://localhost:9091/swagger-ui.html |
| Gateway | http://localhost:8888 |

---

## Common Errors

| Error | Cause | Fix |
|-------|-------|-----|
| `401 Unauthorized` | Missing or expired token | Login again |
| `403 Forbidden` | Wrong role | Use correct user token |
| `404 Not Found` | Wrong ID | Check the ID exists |
| `400 Bad Request` | Missing fields | Check request body |
| `503 Service Unavailable` | Downstream service down + circuit open | Start the missing service |
| `"Catalog service is currently unavailable"` | Circuit breaker fired | catalog-service is down, start it |
