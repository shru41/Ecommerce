# Product Management & Order Processing System

A complete microservices-based e-commerce system built with Spring Boot 3.2.0 and React 18, featuring role-based access control, inventory management, and order processing.

> **📥 New to this project?** Start with [README_FIRST.md](./README_FIRST.md) for quick setup instructions!

## Architecture Overview

This system follows a microservices architecture with the following services:

1. **Service Discovery (Eureka Server)** - Service registration and discovery
2. **API Gateway** - Single entry point for all client requests
3. **User Service** - User management, authentication, and authorization
4. **Product Service** - Product and category management
5. **Inventory Service** - Inventory and stock management
6. **Cart Service** - Shopping cart management
7. **Order Service** - Order processing and management
8. **Frontend Client** - React.js + Redux web application

## Technology Stack

- **Framework**: Spring Boot 3.2.x
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA with Hibernate
- **Inter-service Communication**: OpenFeign, RestTemplate
- **Security**: Spring Security with JWT
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- Docker & Docker Compose
- PostgreSQL 14+ (or use Docker)

## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd product-order-system
```

### 2. Start Services with Docker Compose

```bash
docker-compose up -d
```

This will start:
- PostgreSQL database
- Eureka Server
- All microservices
- API Gateway

### 3. Access Services

- **Frontend Application**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **Backend Services**: Ports 8081-8085

## Manual Setup

### 1. Database Setup

Create PostgreSQL database:

```sql
CREATE DATABASE product_order_system;
```

Or use the provided SQL scripts in each service's `src/main/resources/db/migration/` directory.

### 2. Build All Services

```bash
mvn clean install -DskipTests
```

### 3. Run Services in Order

1. **Eureka Server** (port 8761)
2. **User Service** (port 8081)
3. **Product Service** (port 8082)
4. **Inventory Service** (port 8083)
5. **Cart Service** (port 8084)
6. **Order Service** (port 8085)
7. **API Gateway** (port 8080)

## Database Schema

### Users & Roles
- `users` - User information
- `roles` - Role definitions (USER, ADMIN, SUPER_ADMIN)
- `user_roles` - User-role mapping
- `addresses` - User addresses

### Products & Categories
- `categories` - Product categories
- `products` - Product information
- `inventory` - Product inventory/stock

### Cart & Orders
- `cart` - Shopping cart
- `cart_items` - Cart items
- `orders` - Order information
- `order_items` - Order line items

See individual service README files for detailed schema.

## API Documentation

### Base URL
All APIs are accessed through the API Gateway: `http://localhost:8080`

### Authentication
Most endpoints require JWT authentication. Include the token in the header:
```
Authorization: Bearer <token>
```

### Sample API Requests

See [API_REQUESTS.md](./API_REQUESTS.md) for detailed API documentation and sample requests.

## Roles & Permissions

### USER
- View products by category
- Add/update/remove cart items
- Add/manage addresses
- Place orders (with inventory validation)

### ADMIN
- All USER permissions
- Add/update products
- Manage product prices and inventory
- Enable/disable products
- Assign categories to products

### SUPER_ADMIN
- All ADMIN permissions
- Manage users and roles
- Manage categories
- View all orders across the system

## Features

- ✅ Role-based access control (RBAC)
- ✅ JWT-based authentication
- ✅ Inventory validation before checkout
- ✅ Real-time inventory updates
- ✅ Shopping cart management
- ✅ Order processing with payment simulation
- ✅ Address management
- ✅ Product categorization
- ✅ Microservices architecture
- ✅ Service discovery and load balancing
- ✅ API Gateway with routing
- ✅ Inter-service communication
- ✅ Docker containerization
- ✅ Database migrations

## Project Structure

```
product-order-system/
├── eureka-server/          # Service Discovery
├── api-gateway/            # API Gateway
├── user-service/           # User Management
├── product-service/        # Product Management
├── inventory-service/      # Inventory Management
├── cart-service/          # Cart Management
├── order-service/         # Order Processing
├── docker-compose.yml     # Docker orchestration
└── README.md             # This file
```

## Development

### Running Individual Services

Each service can be run independently:

```bash
cd <service-name>
mvn spring-boot:run
```

### Testing

Run tests for all services:

```bash
mvn test
```

## Deployment

See [DEPLOYMENT.md](./DEPLOYMENT.md) for deployment instructions.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

MIT License
