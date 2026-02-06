# Multi-tenant Commerce Ingestion API

A Spring Boot-based REST API for managing multi-tenant eCommerce orders, fulfillments, and tracking information with complete CRUD operations for Organizations, Websites, Orders, Fulfillments, Tracking, and Tracking Events.

## Technology Stack

- **Java 17+**
- **Spring Boot 3.2+**
- **Spring Data JPA**
- **Spring Security** with JWT Authentication
- **MySQL 8.0+**
- **Maven**
- **Caffeine Cache** for high-performance caching
- **Spring Mail** for email notifications

## Features

- ✅ **Multi-tenant architecture** with organization-level data isolation
- ✅ **JWT Authentication** with role-based access control (ADMIN, USER roles)
- ✅ **Complete CRUD operations** for:
  - Organizations (Tenants)
  - Websites (Stores)
  - Orders with Order Items
  - Fulfillments
  - Tracking
  - Tracking Events
- ✅ **Multi-tenant API endpoints** (`/api/v1/{tenantId}/...`)
- ✅ **Date-time range filtering** for all entities
- ✅ **Pagination support** with customizable sorting
- ✅ **Search by external IDs** and order numbers
- ✅ **Proper error handling** with meaningful error messages
- ✅ **Clean layered architecture** (Controller → Service → Repository)
- ✅ **Request/Response logging** with correlation IDs
- ✅ **Performance monitoring** and metrics
- ✅ **Rate limiting** for API protection
- ✅ **Caching** for improved performance

## Project Structure

```
src/main/java/com/example/FennixCommerceJavaAssignment/
├── controller/          # REST controllers
│   ├── AuthenticationController.java
│   ├── OrganizationController.java
│   ├── WebsiteController.java
│   ├── OrderController.java
│   ├── OrderIngestionController.java
│   ├── FulfillmentController.java
│   ├── TrackingController.java
│   └── TrackingEventController.java
├── service/             # Business logic layer
├── repository/         # Data access layer
├── model/
│   ├── entity/         # JPA entities (UUID with BINARY(16))
│   └── enums/          # Enum types
├── dto/                # Data Transfer Objects
├── exception/          # Exception handling
├── config/             # Configuration classes
│   ├── SecurityConfig.java
│   ├── TenantContext.java
│   └── CacheConfig.java
└── security/           # JWT authentication
```

## Database Setup

### 1. Create MySQL Database

```sql
CREATE DATABASE IF NOT EXISTS logistics_platform
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

### 2. Run Database Schema Script

Use the provided `complete_database_setup.sql` script to create all tables with proper schema:

```bash
mysql -u your_username -p logistics_platform < complete_database_setup.sql
```

**Important Notes:**
- All UUID columns use `BINARY(16)` format for efficient storage
- Sample data is included in the script
- Tables are created with proper foreign key constraints
- Indexes are optimized for common query patterns

### 3. Update Application Properties

Update `src/main/resources/application.properties` with your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/logistics_platform?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Database Schema Details

- **UUID Format**: All IDs are stored as `BINARY(16)` in MySQL
- **Entities**: Organization (tenant), Website (store), Order, OrderItem, Fulfillment, Tracking, TrackingEvent
- **Relationships**: Proper foreign key constraints with CASCADE operations
- **Indexes**: Optimized for tenant-based queries and date range filtering

## Building and Running

### Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6+

### Build the Project

```bash
./mvnw clean package
```

### Run the Application

```bash
./mvnw spring-boot:run
```

Or run the JAR file:

```bash
java -jar target/FennixCommerceJavaAssignment-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## Authentication

The API uses **JWT (JSON Web Token)** authentication. All endpoints (except `/api/auth/login`) require a valid JWT token in the Authorization header.

### Login

```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "roles": ["ADMIN", "USER"],
  "expiresIn": 86400
}
```

### Default Users

- **admin** / **admin123** - ADMIN, USER roles
- **user** / **user123** - USER role
- **apiuser** / **api123** - USER role

### Using JWT Token

Include the token in all API requests:

```bash
Authorization: Bearer YOUR_JWT_TOKEN
```

## API Endpoints

### Authentication

- `POST /api/auth/login` - Login and get JWT token

### Organizations (Tenants)

- `POST /organizations` - Create organization
- `GET /organizations/{orgId}` - Get organization by ID
- `PUT /organizations/{orgId}` - Update organization
- `DELETE /organizations/{orgId}` - Delete organization
- `GET /organizations` - List organizations with filters and pagination

### Websites (Stores)

- `POST /websites` - Create website/store
- `GET /websites/{websiteId}` - Get website by ID
- `PUT /websites/{websiteId}` - Update website
- `DELETE /websites/{websiteId}` - Delete website
- `GET /websites` - List websites with filters and pagination

### Orders (Multi-tenant)

- `POST /api/v1/{tenantId}/orders` - Create or upsert an order
- `GET /api/v1/{tenantId}/orders/{orderId}` - Get order by ID
- `PUT /api/v1/{tenantId}/orders/{orderId}` - Update order (full replace)
- `PATCH /api/v1/{tenantId}/orders/{orderId}` - Update order (partial)
- `DELETE /api/v1/{tenantId}/orders/{orderId}` - Delete order
- `GET /api/v1/{tenantId}/orders` - Search orders with filters and pagination
- `GET /api/v1/{tenantId}/orders/search` - Search orders by external ID/number

**Legacy Endpoints (without tenantId):**
- `POST /api/v1/orders/create` - Create order (uses tenant from header)
- `GET /api/v1/orders/{orderId}` - Get order by ID

### Order Ingestion

- `POST /api/v1/orders/ingest` - Ingest order (tenant from header)
- `POST /api/v1/orders/tenants/{tenantId}/ingest` - Ingest order with tenant in path

### Fulfillments (Multi-tenant)

- `POST /api/v1/{tenantId}/orders/{orderId}/fulfillments` - Create fulfillment
- `GET /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}` - Get fulfillment by ID
- `PUT /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}` - Update fulfillment (full replace)
- `PATCH /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}` - Update fulfillment (partial)
- `DELETE /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}` - Delete fulfillment
- `GET /api/v1/{tenantId}/orders/{orderId}/fulfillments` - List fulfillments with filters
- `GET /api/v1/{tenantId}/orders/{orderId}/fulfillments/search` - Search fulfillments by external ID

### Tracking (Multi-tenant)

- `POST /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings` - Create tracking
- `GET /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}` - Get tracking by ID
- `PUT /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}` - Update tracking
- `PATCH /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}` - Partial update tracking
- `DELETE /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}` - Delete tracking
- `GET /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings` - List trackings with filters

### Tracking Events (Multi-tenant)

- `POST /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}/events` - Create tracking event
- `GET /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}/events/{eventId}` - Get event by ID
- `GET /api/v1/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}/events` - List events with filters

## Postman Collection

A complete Postman collection is provided: `FennixCommerce_API.postman_collection.json`

### Features

- ✅ **Auto-login** - Automatically logs in if token is missing or expired
- ✅ **Auto-save variables** - Saves `orgId`, `tenantId`, `websiteId`, `orderId`, etc. after creation
- ✅ **Auto-sync tenantId** - Automatically syncs `tenantId` from `orgId` before every request
- ✅ **Default values** - Pre-configured with sample data from database setup script
- ✅ **Complete test scripts** - Validates responses and saves IDs automatically

### Setup Order

1. Import `FennixCommerce_API.postman_collection.json` into Postman
2. Run "Login" request to get JWT token (auto-saved)
3. Run "Create Organization" to create tenant (auto-saves `orgId` and `tenantId`)
4. Run "Create Website" to create store (auto-saves `websiteId`)
5. Run "Create Order" to create order (auto-saves `orderId`)

All subsequent requests will automatically use the saved variables.

## Example API Calls

### 1. Create Organization

```bash
curl -X POST http://localhost:8080/organizations \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "Fennix Commerce Demo"
  }'
```

### 2. Create Website

```bash
curl -X POST http://localhost:8080/websites \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "orgId": "123e4567-e89b-12d3-a456-426614174000",
    "code": "DEMO-STORE-001",
    "name": "Demo Store",
    "platform": "SHOPIFY",
    "domain": "demo.fennixcommerce.com"
  }'
```

### 3. Create Order (with Order Items)

```bash
curl -X POST http://localhost:8080/api/v1/123e4567-e89b-12d3-a456-426614174000/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "orgId": "123e4567-e89b-12d3-a456-426614174000",
    "websiteId": "223e4567-e89b-12d3-a456-426614174000",
    "externalOrderId": "EXT-ORDER-001",
    "externalOrderNumber": "ORD-2024-001",
    "status": "CREATED",
    "financialStatus": "PAID",
    "fulfillmentStatus": "UNFULFILLED",
    "customerEmail": "customer1@example.com",
    "orderTotal": 99.99,
    "currency": "USD",
    "orderItems": [
      {
        "lineItemId": "LINE-ITEM-001",
        "sku": "SKU-001",
        "productTitle": "Premium Wireless Headphones",
        "quantity": 1,
        "unitPrice": 99.99
      }
    ]
  }'
```

**Note:** Order items are automatically created when order is created. If `orderItems` array is provided, all items will be created along with the order.

### 4. Search Orders

```bash
curl "http://localhost:8080/api/v1/123e4567-e89b-12d3-a456-426614174000/orders?websiteId=223e4567-e89b-12d3-a456-426614174000&status=CREATED&page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 5. Create Fulfillment

```bash
curl -X POST http://localhost:8080/api/v1/123e4567-e89b-12d3-a456-426614174000/orders/{orderId}/fulfillments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "externalFulfillmentId": "EXT-FULFILL-001",
    "fulfillmentStatus": "SHIPPED",
    "carrier": "UPS",
    "serviceLevel": "GROUND",
    "shippedAt": "2024-01-16T16:00:00"
  }'
```

### 6. Create Tracking (with Tracking Events)

```bash
curl -X POST http://localhost:8080/api/v1/123e4567-e89b-12d3-a456-426614174000/orders/{orderId}/fulfillments/{fulfillmentId}/trackings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "trackingNumber": "TRACK-123456789",
    "trackingUrl": "https://tracking.ups.com/TRACK-123456789",
    "carrier": "UPS",
    "trackingStatus": "IN_TRANSIT",
    "isPrimary": true,
    "trackingEvents": [
      {
        "eventTime": "2024-01-16T16:00:00",
        "eventCode": "SHIPPED",
        "eventDescription": "Package shipped from warehouse",
        "eventCity": "New York",
        "eventState": "NY",
        "eventCountry": "USA",
        "eventZip": "10001",
        "source": "CARRIER"
      }
    ]
  }'
```

**Note:** Tracking events are automatically created when tracking is created. If `trackingEvents` array is provided, all events will be created along with the tracking. `eventHash` will be auto-generated if not provided.

## Query Parameters

### Pagination

- `page` - Page number (default: 0)
- `size` - Page size (default: 50)
- `sort` - Sort field and direction (default: `updatedAt,desc`)

Example: `?page=0&size=20&sort=createdAt,asc`

### Filtering

**Orders:**
- `websiteId` - Filter by website/store
- `status` - Order status (CREATED, CANCELLED, CLOSED)
- `financialStatus` - Financial status (PAID, PENDING, etc.)
- `fulfillmentStatus` - Fulfillment status (UNFULFILLED, FULFILLED, etc.)
- `from` - Start date (ISO 8601 format)
- `to` - End date (ISO 8601 format)

**Websites:**
- `orgId` - Filter by organization
- `status` - Website status (ACTIVE, INACTIVE)
- `platform` - Platform type (SHOPIFY, MAGENTO, etc.)

**Fulfillments:**
- `status` - Fulfillment status
- `carrier` - Carrier name
- `from` / `to` - Date range

**Tracking:**
- `status` - Tracking status
- `carrier` - Carrier name
- `trackingNumber` - Tracking number

## Important Notes

- **UUID Format**: All IDs are stored as `BINARY(16)` in MySQL (handled automatically by JPA with `@GeneratedValue(strategy = GenerationType.UUID)`)
- **Multi-tenant Isolation**: Enforced at the service layer - all queries automatically filter by tenantId
- **Error Handling**: All endpoints return proper HTTP status codes with meaningful error messages
- **Validation**: Request validation using Jakarta Bean Validation
- **Pagination Defaults**: `page=0`, `size=50`, `sort=updatedAt,desc`
- **Auto-timestamps**: `createdAt` and `updatedAt` are automatically managed by `@PrePersist` and `@PreUpdate`
- **Cascade Operations**: Order items are deleted when order is deleted, tracking events are deleted when tracking is deleted

## Recent Fixes & Improvements

### Database & Entity Fixes

1. **Organization Entity**: Added `@GeneratedValue(strategy = GenerationType.UUID)` for proper UUID generation
2. **Website Entity**: Removed default UUID initialization to prevent detached entity issues
3. **Database Schema**: Updated to use `BINARY(16)` for all UUID columns (matches entity definitions)
4. **Complete Database Setup**: Provided `complete_database_setup.sql` with proper schema and sample data

### Postman Collection Improvements

1. **Auto-sync tenantId**: Pre-request script automatically syncs `tenantId` from `orgId`
2. **Auto-save variables**: All IDs are automatically saved after creation
3. **Default fallback**: Default `tenantId` set if not available
4. **Complete documentation**: Updated collection description with all features

## Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/logistics_platform
spring.datasource.username=your_username
spring.datasource.password=your_password

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT
jwt.secret=YourSecretKey
jwt.expiration=86400000

# Cache
spring.cache.type=caffeine
spring.cache.caffeine.spec=maximumSize=500,expireAfterWrite=10m

# Rate Limiting
rate.limit.enabled=true
rate.limit.requests-per-period=100
rate.limit.period-seconds=60
```

## Troubleshooting

### Common Issues

1. **UUID Conversion Error**: Ensure database uses `BINARY(16)` format (run `complete_database_setup.sql`)
2. **TenantId Not Found**: Make sure to create organization first and `tenantId` will be auto-synced
3. **Detached Entity Error**: Fixed in Website entity - ensure you're using the latest code
4. **Connection Refused**: Check MySQL is running and credentials are correct

### Database Reset

To reset the database completely:

```bash
mysql -u your_username -p logistics_platform < complete_database_setup.sql
```

## Future Enhancements

- [x] Organizations and Websites CRUD APIs ✅
- [x] Tracking CRUD APIs ✅
- [x] JWT Authentication/Authorization ✅
- [ ] Unit and integration tests
- [ ] API documentation with Swagger/OpenAPI UI
- [ ] Event-based processing improvements
- [ ] WebSocket support for real-time updates
- [ ] Advanced analytics and reporting

## License

This project is part of the Fennix Commerce Java Assignment.

## Support

For issues or questions, please refer to the API documentation or contact the development team.

---

**Last Updated**: February 6, 2026
