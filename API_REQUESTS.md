# API Documentation & Sample Requests

Base URL: `http://localhost:8080` (API Gateway)

## Authentication

Most endpoints require JWT authentication. Include the token in the header:
```
Authorization: Bearer <token>
```

---

## 1. User Service APIs

### 1.1 Register User
**POST** `/api/users/auth/register?password=<password>`

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890"
}
```

**Response:**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "enabled": true,
  "roles": ["USER"]
}
```

### 1.2 Login
**POST** `/api/users/auth/login`

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "roles": ["USER"]
}
```

### 1.3 Get User by ID
**GET** `/api/users/{id}`

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "enabled": true,
  "roles": ["USER"]
}
```

### 1.4 Add Address
**POST** `/api/users/{userId}/addresses`

**Headers:**
```
Authorization: Bearer <token>
```

**Request Body:**
```json
{
  "street": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "country": "USA",
  "addressType": "HOME",
  "isDefault": true
}
```

### 1.5 Get User Addresses
**GET** `/api/users/{userId}/addresses`

**Headers:**
```
Authorization: Bearer <token>
```

### 1.6 Assign Role (SUPER_ADMIN only)
**POST** `/api/users/{userId}/roles/{roleName}`

**Headers:**
```
Authorization: Bearer <super_admin_token>
```

**Example:** `/api/users/1/roles/ADMIN`

---

## 2. Product Service APIs

### 2.1 Create Category (ADMIN/SUPER_ADMIN)
**POST** `/api/products/categories`

**Headers:**
```
Authorization: Bearer <admin_token>
```

**Request Body:**
```json
{
  "name": "Electronics",
  "description": "Electronic products and gadgets",
  "enabled": true
}
```

### 2.2 Get All Categories
**GET** `/api/products/categories?enabled=true`

**Response:**
```json
[
  {
    "id": 1,
    "name": "Electronics",
    "description": "Electronic products and gadgets",
    "enabled": true
  }
]
```

### 2.3 Create Product (ADMIN/SUPER_ADMIN)
**POST** `/api/products`

**Headers:**
```
Authorization: Bearer <admin_token>
```

**Request Body:**
```json
{
  "name": "iPhone 15",
  "description": "Latest iPhone model",
  "price": 999.99,
  "categoryId": 1,
  "enabled": true,
  "imageUrl": "https://example.com/iphone15.jpg"
}
```

### 2.4 Get Products by Category
**GET** `/api/products?categoryId=1&enabled=true`

**Response:**
```json
[
  {
    "id": 1,
    "name": "iPhone 15",
    "description": "Latest iPhone model",
    "price": 999.99,
    "categoryId": 1,
    "categoryName": "Electronics",
    "enabled": true,
    "imageUrl": "https://example.com/iphone15.jpg"
  }
]
```

### 2.5 Update Product (ADMIN/SUPER_ADMIN)
**PUT** `/api/products/{id}`

**Headers:**
```
Authorization: Bearer <admin_token>
```

**Request Body:**
```json
{
  "price": 899.99,
  "enabled": true
}
```

---

## 3. Inventory Service APIs

### 3.1 Create Inventory (ADMIN/SUPER_ADMIN)
**POST** `/api/inventory`

**Headers:**
```
Authorization: Bearer <admin_token>
```

**Request Body:**
```json
{
  "productId": 1,
  "quantity": 100
}
```

### 3.2 Get Inventory by Product ID
**GET** `/api/inventory/product/{productId}`

**Response:**
```json
{
  "id": 1,
  "productId": 1,
  "quantity": 100,
  "reservedQuantity": 0,
  "availableQuantity": 100
}
```

### 3.3 Update Inventory (ADMIN/SUPER_ADMIN)
**PUT** `/api/inventory/product/{productId}?quantity=150`

**Headers:**
```
Authorization: Bearer <admin_token>
```

### 3.4 Check Inventory Availability
**POST** `/api/inventory/check`

**Request Body:**
```json
{
  "productQuantities": {
    "1": 5,
    "2": 10
  }
}
```

**Response:**
```json
{
  "available": true,
  "insufficientItems": []
}
```

---

## 4. Cart Service APIs

### 4.1 Get Cart
**GET** `/api/cart/user/{userId}`

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "id": 1,
  "userId": 1,
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "iPhone 15",
      "quantity": 2,
      "price": 999.99
    }
  ],
  "totalAmount": 1999.98
}
```

### 4.2 Add Item to Cart
**POST** `/api/cart/user/{userId}/items`

**Headers:**
```
Authorization: Bearer <token>
```

**Request Body:**
```json
{
  "productId": 1,
  "quantity": 2
}
```

### 4.3 Update Cart Item
**PUT** `/api/cart/user/{userId}/items/{itemId}?quantity=3`

**Headers:**
```
Authorization: Bearer <token>
```

### 4.4 Remove Item from Cart
**DELETE** `/api/cart/user/{userId}/items/{itemId}`

**Headers:**
```
Authorization: Bearer <token>
```

### 4.5 Validate Cart Inventory
**POST** `/api/cart/user/{userId}/validate`

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "available": true,
  "insufficientItems": []
}
```

### 4.6 Clear Cart
**DELETE** `/api/cart/user/{userId}`

**Headers:**
```
Authorization: Bearer <token>
```

---

## 5. Order Service APIs

### 5.1 Create Order
**POST** `/api/orders`

**Headers:**
```
Authorization: Bearer <token>
```

**Request Body:**
```json
{
  "userId": 1,
  "addressId": 1,
  "paymentMethod": "CREDIT_CARD"
}
```

**Response:**
```json
{
  "id": 1,
  "userId": 1,
  "addressId": 1,
  "status": "CONFIRMED",
  "totalAmount": 1999.98,
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "iPhone 15",
      "quantity": 2,
      "price": 999.99,
      "subtotal": 1999.98
    }
  ],
  "createdAt": "2026-01-29T10:00:00",
  "updatedAt": "2026-01-29T10:00:01",
  "paymentMethod": "CREDIT_CARD",
  "paymentStatus": "COMPLETED"
}
```

### 5.2 Get Order by ID
**GET** `/api/orders/{id}`

**Headers:**
```
Authorization: Bearer <token>
```

### 5.3 Get Orders by User ID
**GET** `/api/orders/user/{userId}`

**Headers:**
```
Authorization: Bearer <token>
```

### 5.4 Get All Orders (SUPER_ADMIN)
**GET** `/api/orders`

**Headers:**
```
Authorization: Bearer <super_admin_token>
```

### 5.5 Get Orders by Status
**GET** `/api/orders?status=PENDING`

**Headers:**
```
Authorization: Bearer <token>
```

### 5.6 Update Order Status (ADMIN/SUPER_ADMIN)
**PUT** `/api/orders/{id}/status?status=SHIPPED`

**Headers:**
```
Authorization: Bearer <admin_token>
```

### 5.7 Cancel Order
**PUT** `/api/orders/{id}/cancel`

**Headers:**
```
Authorization: Bearer <token>
```

---

## Complete Flow Example

### Step 1: Register User
```bash
curl -X POST http://localhost:8080/api/users/auth/register?password=password123 \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### Step 2: Login
```bash
curl -X POST http://localhost:8080/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

Save the token from response.

### Step 3: Add Address
```bash
curl -X POST http://localhost:8080/api/users/1/addresses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA",
    "addressType": "HOME",
    "isDefault": true
  }'
```

### Step 4: Add Product to Cart
```bash
curl -X POST http://localhost:8080/api/cart/user/1/items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### Step 5: Validate Cart
```bash
curl -X POST http://localhost:8080/api/cart/user/1/validate \
  -H "Authorization: Bearer <token>"
```

### Step 6: Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "userId": 1,
    "addressId": 1,
    "paymentMethod": "CREDIT_CARD"
  }'
```

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2026-01-29T10:00:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "email": "Email should be valid"
  }
}
```

### 404 Not Found
```json
{
  "timestamp": "2026-01-29T10:00:00",
  "status": 404,
  "error": "Resource Not Found",
  "message": "Product not found with id: 999"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2026-01-29T10:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Error message here"
}
```
