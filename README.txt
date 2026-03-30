================================================================================
  PHARMA MICROSERVICES PLATFORM - PROJECT README
  Created By: Namratha
================================================================================

  Spring Boot 3.2.5 | Spring Cloud 2023.0.1 | Java 17 | MySQL | RabbitMQ
  Zipkin | Swagger/OpenAPI 3 | SonarLint | JWT (HS256) | CSRF Disabled

================================================================================
PROJECT OVERVIEW
================================================================================

A full-stack pharmacy management platform built as a microservices architecture.
Customers can browse medicines, upload prescriptions, and place orders. Admins
manage inventory, approve prescriptions, and monitor the dashboard. Payments are
processed and notifications are sent asynchronously via RabbitMQ.

Base Package: com.capg.pharma
Service Packages: com.capg.pharma.authservice / catalogservice / orderservice /
                  adminservice / paymentservice / notificationservice /
                  gatewayservice / eurekaserver

--------------------------------------------------------------------------------
SERVICES SUMMARY
--------------------------------------------------------------------------------

Service               Port   Database       Purpose
--------------------  -----  -------------  ------------------------------------
eureka-server         8761   none           Service registry (Netflix Eureka)
gateway-service       8888   none           API gateway, JWT routing, Swagger UI
auth-service          9091   auth_db        User registration, login, JWT issuance
catalog-service       9092   catalog_db     Medicine catalog, categories, prescriptions
order-service         9093   order_db       Order placement and lifecycle management
admin-service         9094   admin_db       Admin dashboard, audit logging, orchestration
payment-service       9095   payment_db     Payment processing and transaction records
notification-service  9096   none           Async notifications via RabbitMQ

--------------------------------------------------------------------------------
ARCHITECTURE DIAGRAM
--------------------------------------------------------------------------------

  Client
    |
    v
  [gateway-service :8888]  <-- validates JWT, routes, injects X-Auth-User
    |         |         |         |          |           |
    v         v         v         v          v           v
 auth-svc  catalog-svc order-svc admin-svc payment-svc notif-svc
  :9091     :9092       :9093     :9094      :9095       :9096
    |         |           |         |                      ^
    |         |           |         |                      |
    |         +<----------+         |                   RabbitMQ
    |         +<--------------------+                   (async)
    |         |
    v         v
  auth_db  catalog_db  order_db  admin_db  payment_db

  All services register with Eureka (:8761)
  Zipkin collects traces from all services (:9411)

--------------------------------------------------------------------------------
SWAGGER UI — AGGREGATED DROPDOWN (ALL SERVICES IN ONE PAGE)
--------------------------------------------------------------------------------

  Single URL:  http://localhost:9091/swagger-ui.html

  This is the auth-service Swagger UI configured with a dropdown that loads
  all 6 services. The browser fetches each service's spec directly by port.

  Dropdown options:
    Auth Service         -> fetches http://localhost:9091/v3/api-docs
    Catalog Service      -> fetches http://localhost:9092/v3/api-docs
    Order Service        -> fetches http://localhost:9093/v3/api-docs
    Admin Service        -> fetches http://localhost:9094/v3/api-docs
    Payment Service      -> fetches http://localhost:9095/v3/api-docs
    Notification Service -> fetches http://localhost:9096/v3/api-docs

  How to use:
    1. Open http://localhost:9091/swagger-ui.html
    2. Select "Auth Service" from the dropdown (top-right)
    3. POST /api/auth/login -> copy the token from the response
    4. Click "Authorize" (lock icon) -> paste token (without "Bearer ")
    5. Switch to any service in the dropdown and test endpoints

--------------------------------------------------------------------------------
ZIPKIN DISTRIBUTED TRACING
--------------------------------------------------------------------------------

  URL: http://localhost:9411

  All services send traces to Zipkin automatically.
  Click "Run Query" to see recent traces.
  Click a trace to see the full call chain across services.

  Sampling: 100% (probability: 1.0) — all requests are traced.
  For production, reduce to 0.1 (10%).

--------------------------------------------------------------------------------
RABBITMQ
--------------------------------------------------------------------------------

  Management UI: http://localhost:15672  (guest / guest)
  AMQP Port:     5672

  Exchange:    pharmacy.exchange (TopicExchange, durable)
  Queue:       notification.queue (durable)
  Routing Key: notification.send

  Flow: order-service publishes ORDER_PLACED -> notification-service consumes it
  Failure isolation: if RabbitMQ is down, orders still succeed (non-critical path)

--------------------------------------------------------------------------------
SONARLINT
--------------------------------------------------------------------------------

  Install in Eclipse: Help -> Eclipse Marketplace -> search "SonarLint"
  Maven plugin (in parent pom.xml):
    mvn sonar:sonar -Dsonar.host.url=http://localhost:9000

  See guides/SONARLINT_GUIDE.txt for full setup instructions.

--------------------------------------------------------------------------------
INTER-SERVICE CALL MAP
--------------------------------------------------------------------------------

order-service
  -> catalog-service   (Feign) GET /api/catalog/medicines/{id}   [price lookup]
  -> payment-service   (Feign) POST /api/payments/process        [optional]
  -> notification-service (RabbitMQ) ORDER_PLACED event          [async]

admin-service
  -> catalog-service   (Feign) full medicine CRUD + prescriptions
  -> order-service     (Feign) order listing, status update, revenue

gateway-service
  -> all services      (HTTP routing via Eureka lb://)

--------------------------------------------------------------------------------
DATABASE SCHEMA OVERVIEW
--------------------------------------------------------------------------------

auth_db
  users           (id, name, email, password)
  user_roles      (user_id FK, role)

catalog_db
  categories      (id, name, description)
  medicines       (id, name, description, price, stock_quantity,
                   requires_prescription, expiry_date, category_id FK)
  prescriptions   (id, customer_id, customer_email, image_url,
                   status, rejection_reason, uploaded_at)

order_db
  orders          (id, customer_id, customer_email, status,
                   total_amount, delivery_address, created_at)
  order_items     (id, order_id FK, medicine_id, medicine_name,
                   quantity, unit_price)

admin_db
  audit_logs      (id, admin_email, action, target_entity,
                   target_id, details, timestamp)

payment_db
  payments        (id, order_id, customer_id, amount,
                   payment_method, status, transaction_id, created_at)

NOTE: Cross-database foreign keys are LOGICAL only — no hard DB constraints
across schemas. Referential integrity is enforced at the application layer.

--------------------------------------------------------------------------------
SECURITY MODEL
--------------------------------------------------------------------------------

  - CSRF: DISABLED on all services (stateless JWT REST APIs)
  - Sessions: STATELESS on all services (no HttpSession created anywhere)
  - JWT: HS256, 24h expiry, configurable via JWT_SECRET env var

  Flow:
    1. POST /api/auth/login -> receive JWT
    2. Send JWT as: Authorization: Bearer <token>
    3. Gateway validates JWT, injects X-Auth-User and X-Auth-Roles headers
    4. Downstream services re-validate JWT via their own JwtAuthFilter
    5. Role-based access via @PreAuthorize("hasRole('ADMIN')")

  Roles:
    CUSTOMER  - browse medicines, upload prescriptions, place orders
    ADMIN     - full access: dashboard, inventory, prescription approval

--------------------------------------------------------------------------------
CUSTOM EXCEPTIONS
--------------------------------------------------------------------------------

auth-service:
  UserAlreadyExistsException    - signup with duplicate email (409)
  UserNotFoundException         - login with unregistered email (404)
  InvalidCredentialsException   - login with wrong password (401)

catalog-service:
  MedicineNotFoundException     - medicine ID not found (404)
  CategoryNotFoundException     - categoryId not found (404)
  PrescriptionNotFoundException - prescription ID not found (404)

order-service:
  OrderNotFoundException        - order ID not found (404)
  InvalidOrderStatusException   - invalid status string (400)

payment-service:
  PaymentNotFoundException      - no payment for given orderId (404)
  PaymentProcessingException    - payment gateway failure (422)

admin-service:
  AdminServiceException         - general admin business rule violations (400)

All services return standardized error responses:
  {
    "timestamp": "2026-03-30T10:00:00",
    "status": 409,
    "error": "Conflict",
    "message": "Email already registered: user@example.com"
  }

================================================================================
RUNNING THE PROJECT
================================================================================

Prerequisites:
  - Java 17+
  - Maven 3.8+
  - MySQL 8+ running on port 3306
  - RabbitMQ running on port 5672 (guest/guest)
  - Zipkin running on port 9411

Start Zipkin (Docker):
  docker run -d --name zipkin -p 9411:9411 openzipkin/zipkin

Start RabbitMQ (Docker):
  docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3.13-management

Or use Docker Compose for all infrastructure:
  docker-compose up rabbitmq zipkin mysql

Start order (run each as a Spring Boot app):
  1. eureka-server      (wait for http://localhost:8761 to be ready)
  2. gateway-service
  3. auth-service
  4. catalog-service
  5. order-service
  6. admin-service
  7. payment-service
  8. notification-service

Build all:
  mvn clean install -DskipTests

Run all tests:
  mvn test

Run tests for a single service:
  mvn test -pl auth-service

================================================================================
TEST COVERAGE SUMMARY
================================================================================

Service               Test Class                          Tests   Status
--------------------  ----------------------------------  ------  ------
auth-service          AuthServiceTest                     7       PASS
auth-service          AuthControllerTest                  6       PASS
catalog-service       MedicineServiceTest                 11      PASS
catalog-service       PrescriptionServiceTest             7       PASS
order-service         OrderServiceTest                    9       PASS
payment-service       PaymentServiceTest                  4       PASS
admin-service         AdminServiceTest                    7       PASS
notification-service  NotificationListenerTest            2       PASS
                                                   TOTAL: 53

All tests use JUnit 5 + Mockito. No real DB, RabbitMQ, or Eureka required.
AuthControllerTest uses excludeAutoConfiguration = SecurityAutoConfiguration
so tests run without needing JWT tokens.

================================================================================
DESIGN DECISIONS
================================================================================

1. CSRF DISABLED EVERYWHERE
   All services are stateless REST APIs behind the gateway. CSRF only matters
   for browser form submissions with session cookies — not applicable here.

2. PRICE/NAME SNAPSHOT IN ORDER ITEMS
   order_items stores medicine_name and unit_price at order time so historical
   orders always reflect what the customer actually paid.

3. ADMIN SERVICE AS ORCHESTRATOR
   admin-service has its own DB (audit_logs only) and delegates all data
   operations to catalog-service and order-service via Feign.

4. NOTIFICATION FAILURE ISOLATION
   NotificationPublisher wraps publish in try-catch. If RabbitMQ is down,
   orders still succeed — notifications are non-critical.

5. PREFER-IP-ADDRESS: TRUE
   All services register with Eureka using IP address (not hostname) to avoid
   Windows mDNS hostname resolution issues (e.g. Ashis.mshome.net).

6. EUREKA STANDALONE MODE
   eureka.server.enable-self-preservation=false stops the peer replication
   timeout spam in logs when running a single Eureka node.

================================================================================
GUIDE FILES
================================================================================

  guides/SWAGGER_GUIDE.txt    - Swagger UI setup, dropdown usage, JWT auth
  guides/ZIPKIN_GUIDE.txt     - Zipkin setup, reading traces, sampling config
  guides/RABBITMQ_GUIDE.txt   - RabbitMQ setup, publisher/consumer code
  guides/SONARLINT_GUIDE.txt  - SonarLint Eclipse install, SonarQube setup

================================================================================
