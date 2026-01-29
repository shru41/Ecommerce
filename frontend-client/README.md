# E-Commerce Frontend - React + Redux

Modern React.js frontend application with Redux state management, integrated with the microservices backend.

## Features

- ✅ User Authentication (Login/Register)
- ✅ Product Browsing with Category Filtering
- ✅ Shopping Cart Management
- ✅ Checkout Process with Address Management
- ✅ Order History & Details
- ✅ User Profile
- ✅ Responsive Design
- ✅ Toast Notifications
- ✅ Loading States
- ✅ Error Handling

## Technology Stack

- **React 18** - UI Library
- **Redux Toolkit** - State Management
- **React Router** - Navigation
- **Axios** - HTTP Client
- **React Toastify** - Notifications
- **Vite** - Build Tool
- **CSS3** - Styling

## Setup

### Prerequisites

- Node.js 18+ and npm

### Installation

```bash
cd frontend-client
npm install
```

### Development

```bash
npm run dev
```

The app will be available at `http://localhost:3000`

### Build for Production

```bash
npm run build
```

## Environment Variables

Create a `.env` file:

```
VITE_API_URL=http://localhost:8080
```

## Integration with Backend

The frontend communicates with the backend through the API Gateway at `http://localhost:8080`.

All API calls are made through:
- `src/services/api.js` - Axios instance with interceptors
- Redux slices handle async operations
- JWT tokens are automatically included in requests

## Project Structure

```
frontend-client/
├── src/
│   ├── components/       # Reusable components
│   │   ├── common/      # Loading, etc.
│   │   ├── layout/      # Navbar
│   │   └── products/    # ProductCard
│   ├── pages/           # Page components
│   │   ├── Login.jsx
│   │   ├── Register.jsx
│   │   ├── Products.jsx
│   │   ├── Cart.jsx
│   │   ├── Checkout.jsx
│   │   ├── Orders.jsx
│   │   └── Profile.jsx
│   ├── store/           # Redux store
│   │   ├── store.js
│   │   └── slices/      # Redux slices
│   ├── services/        # API services
│   ├── App.jsx          # Main app component
│   └── main.jsx         # Entry point
├── public/              # Static assets
└── package.json
```

## Redux Store Structure

- **auth** - Authentication state (user, token)
- **products** - Products and categories
- **cart** - Shopping cart items
- **orders** - Orders and addresses

## Features in Detail

### Authentication
- Login with username/password
- Registration with validation
- JWT token management
- Protected routes

### Products
- Browse products by category
- Search and filter
- Product details
- Add to cart

### Cart
- View cart items
- Update quantities
- Remove items
- Cart validation

### Checkout
- Select shipping address
- Add new addresses
- Choose payment method
- Place order with inventory validation

### Orders
- View order history
- Order details
- Order status tracking

## Docker Deployment

The frontend is containerized using Docker with Nginx:

```bash
docker build -t frontend-client .
docker run -p 3000:80 frontend-client
```

Or use docker-compose from the root directory.
