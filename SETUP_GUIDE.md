# Complete Setup Guide - Product Management & Order Processing System

## 📋 Table of Contents
1. [Prerequisites](#prerequisites)
2. [Download/Clone Project](#downloadclone-project)
3. [Quick Start with Docker](#quick-start-with-docker)
4. [Manual Setup](#manual-setup)
5. [Running Frontend](#running-frontend)
6. [Verification Checklist](#verification-checklist)
7. [Troubleshooting](#troubleshooting)

---

## Prerequisites

### Required Software
- **Java 17** or higher ([Download](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html))
- **Maven 3.8+** ([Download](https://maven.apache.org/download.cgi))
- **Node.js 18+** and npm ([Download](https://nodejs.org/))
- **Docker Desktop** ([Download](https://www.docker.com/products/docker-desktop))
- **Docker Compose** (included with Docker Desktop)
- **PostgreSQL 14+** (optional if using Docker)
- **Git** ([Download](https://git-scm.com/downloads))

### Verify Installation
```bash
# Check Java version
java -version

# Check Maven version
mvn -version

# Check Node.js version
node -v
npm -v

# Check Docker version
docker --version
docker compose version
```

---

## Download/Clone Project

### Option 1: Clone from Git Repository
```bash
# Clone the repository
git clone <your-repository-url>
cd product-order-system
```

### Option 2: Download ZIP
1. Download the project as ZIP file
2. Extract to your desired location
3. Open terminal/command prompt in the extracted folder

### Option 3: Copy from Current Location
If the project is already at `C:\Users\Dell\product-order-system`:
```bash
cd C:\Users\Dell\product-order-system
```

---

## Quick Start with Docker (Recommended)

### Step 1: Navigate to Project Directory
```bash
cd product-order-system
```

### Step 2: Start All Services
```bash
# Start all services in detached mode
docker compose up -d

# Or start with logs visible
docker compose up
```

### Step 3: Wait for Services to Start
Wait 2-3 minutes for all services to initialize. Check status:
```bash
docker compose ps
```

### Step 4: Access the Application
- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761

### Step 5: Stop Services
```bash
docker compose down

# To remove volumes (clears database)
docker compose down -v
```

---

## Manual Setup

### Step 1: Database Setup

#### Option A: Using Docker PostgreSQL
```bash
docker run -d \
  --name postgres \
  -e POSTGRES_DB=product_order_system \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:14-alpine
```

#### Option B: Local PostgreSQL
1. Install PostgreSQL
2. Create database:
```sql
CREATE DATABASE product_order_system;
```
3. Run schema script:
```bash
psql -U postgres -d product_order_system -f database/schema.sql
```

### Step 2: Build Backend Services

```bash
# Build all services
mvn clean install -DskipTests

# Or build individually
cd eureka-server && mvn clean package -DskipTests
cd ../user-service && mvn clean package -DskipTests
# ... repeat for each service
```

### Step 3: Start Services in Order

**Terminal 1 - Eureka Server:**
```bash
cd eureka-server
mvn spring-boot:run
# Wait for: "Started EurekaServerApplication"
```

**Terminal 2 - User Service:**
```bash
cd user-service
mvn spring-boot:run
# Port: 8081
```

**Terminal 3 - Product Service:**
```bash
cd product-service
mvn spring-boot:run
# Port: 8082
```

**Terminal 4 - Inventory Service:**
```bash
cd inventory-service
mvn spring-boot:run
# Port: 8083
```

**Terminal 5 - Cart Service:**
```bash
cd cart-service
mvn spring-boot:run
# Port: 8084
```

**Terminal 6 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
# Port: 8085
```

**Terminal 7 - API Gateway:**
```bash
cd api-gateway
mvn spring-boot:run
# Port: 8080
```

### Step 4: Verify Backend Services

Check Eureka Dashboard: http://localhost:8761
- All services should be registered

Test API Gateway:
```bash
curl http://localhost:8080/api/users/auth/login
# Should return error (expected - needs credentials)
```

---

## Running Frontend

### Step 1: Navigate to Frontend Directory
```bash
cd frontend-client
```

### Step 2: Install Dependencies
```bash
npm install
```

### Step 3: Configure Environment (Optional)
Create `.env` file:
```env
VITE_API_URL=http://localhost:8080
```

### Step 4: Start Development Server
```bash
npm run dev
```

Frontend will be available at: **http://localhost:3000**

### Step 5: Build for Production
```bash
npm run build
```

---

## Verification Checklist

### ✅ Backend Services
- [ ] Eureka Server running on port 8761
- [ ] All 6 microservices registered in Eureka
- [ ] API Gateway accessible on port 8080
- [ ] Database connection successful

### ✅ Frontend
- [ ] Frontend accessible on port 3000
- [ ] Can access login page
- [ ] Can register new user
- [ ] Can login successfully

### ✅ Functionality Tests

**1. User Registration:**
- Go to http://localhost:3000/register
- Fill in details and register
- Should redirect to login page

**2. User Login:**
- Login with registered credentials
- Should redirect to products page

**3. Browse Products:**
- View products list
- Filter by category
- Add products to cart

**4. Cart Management:**
- View cart
- Update quantities
- Remove items

**5. Checkout:**
- Add shipping address
- Select payment method
- Place order successfully

**6. Order History:**
- View orders list
- View order details

### ✅ API Testing

Test with curl or Postman:

```bash
# Register User
curl -X POST "http://localhost:8080/api/users/auth/register?password=password123" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "firstName": "Test",
    "lastName": "User"
  }'

# Login
curl -X POST "http://localhost:8080/api/users/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
# Save the token from response

# Get Products (with token)
curl -X GET "http://localhost:8080/api/products" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## Troubleshooting

### Issue: Port Already in Use
**Solution:**
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

### Issue: Docker Containers Not Starting
**Solution:**
```bash
# Check logs
docker compose logs

# Restart services
docker compose restart

# Rebuild containers
docker compose up --build
```

### Issue: Frontend Can't Connect to Backend
**Solution:**
1. Verify API Gateway is running: http://localhost:8080
2. Check `.env` file has correct API URL
3. Check browser console for CORS errors
4. Verify proxy settings in `vite.config.js`

### Issue: Database Connection Failed
**Solution:**
1. Verify PostgreSQL is running
2. Check database credentials in `application.yml`
3. Verify database exists: `product_order_system`
4. Check network connectivity

### Issue: Services Not Registering in Eureka
**Solution:**
1. Ensure Eureka Server starts first
2. Wait 30-60 seconds for registration
3. Check service logs for errors
4. Verify Eureka URL in `application.yml`

### Issue: Maven Build Fails
**Solution:**
```bash
# Clean and rebuild
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests

# Check Java version
java -version  # Should be 17+
```

### Issue: npm install Fails
**Solution:**
```bash
# Clear cache
npm cache clean --force

# Delete node_modules and reinstall
rm -rf node_modules package-lock.json
npm install

# Use yarn instead
yarn install
```

---

## Project Structure

```
product-order-system/
├── eureka-server/          # Service Discovery (Port 8761)
├── api-gateway/            # API Gateway (Port 8080)
├── user-service/           # User Management (Port 8081)
├── product-service/        # Product Management (Port 8082)
├── inventory-service/      # Inventory Management (Port 8083)
├── cart-service/          # Cart Management (Port 8084)
├── order-service/         # Order Processing (Port 8085)
├── frontend-client/       # React Frontend (Port 3000)
├── database/              # Database scripts
├── docker-compose.yml     # Docker orchestration
├── pom.xml               # Parent Maven POM
├── README.md             # Main documentation
├── API_REQUESTS.md       # API documentation
└── SETUP_GUIDE.md        # This file
```

---

## Quick Commands Reference

### Docker Commands
```bash
# Start all services
docker compose up -d

# View logs
docker compose logs -f

# Stop all services
docker compose down

# Rebuild and start
docker compose up --build

# View running containers
docker compose ps
```

### Maven Commands
```bash
# Build all services
mvn clean install -DskipTests

# Run specific service
cd <service-name>
mvn spring-boot:run

# Build specific service
cd <service-name>
mvn clean package
```

### Frontend Commands
```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

---

## Next Steps

1. **Explore the Application:**
   - Register a new user
   - Browse products
   - Add items to cart
   - Place an order

2. **Test Admin Features:**
   - Create an admin user (via database or API)
   - Add products
   - Manage inventory

3. **Review Code:**
   - Check microservices architecture
   - Review API Gateway routing
   - Explore Redux store structure
   - Study inter-service communication

4. **Customize:**
   - Add new features
   - Modify UI/UX
   - Extend API endpoints
   - Add more microservices

---

## Support

For issues or questions:
1. Check the troubleshooting section above
2. Review service logs: `docker compose logs <service-name>`
3. Check Eureka dashboard for service status
4. Verify all prerequisites are installed correctly

---

## Success Indicators

✅ **Everything is working if:**
- All Docker containers are running (`docker compose ps`)
- Eureka shows all 6 services registered
- Frontend loads at http://localhost:3000
- You can login and browse products
- Cart and checkout work correctly
- Orders are created successfully

🎉 **Congratulations! Your microservices e-commerce system is ready!**
