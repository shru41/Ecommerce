# 🚀 Quick Start Guide

## Fastest Way to Run the Project

### Prerequisites Check
```bash
java -version    # Should show Java 17+
docker --version # Should show Docker installed
node -v          # Should show Node 18+
```

### Step 1: Start Backend (Docker)
```bash
cd product-order-system
docker compose up -d
```

Wait 2-3 minutes for services to start.

### Step 2: Start Frontend
```bash
cd frontend-client
npm install
npm run dev
```

### Step 3: Access Application
- **Frontend**: http://localhost:3000
- **Eureka**: http://localhost:8761
- **API Gateway**: http://localhost:8080

### Step 4: Test the Application
1. Go to http://localhost:3000
2. Click "Register"
3. Create an account
4. Login
5. Browse products and add to cart
6. Checkout and place order

### Stop Everything
```bash
# Stop frontend: Ctrl+C in frontend terminal

# Stop backend
cd product-order-system
docker compose down
```

That's it! 🎉
