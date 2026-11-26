# Restaurant Ordering System

A self-service restaurant ordering application with a customer-facing menu and cart, plus a restaurant-facing screen for managing menu items and processing orders.

The repository contains a Spring Boot REST API and a React/Vite frontend.

## Features

### Customer kiosk

- Browse menu categories and available products.
- View product photos when an image URL is provided.
- Add products to a cart, change quantities, and remove items.
- Enter a 10-digit mobile number and place an order.
- View the generated order number and order summary.

### Restaurant app

- Create and rename menu categories.
- Create, edit, and delete products.
- Set a product as available or unavailable.
- View incoming orders and their details.
- Advance orders through the supported status sequence: PLACED → PREPARING → READY → COMPLETED.

## Technology

| Area | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.3.4, Spring Web, Spring Data JPA, Jakarta Validation |
| Backend build | Maven |
| Local database | H2 in-memory database |
| Backend tests | JUnit 5, Mockito, Spring Boot Test |
| Frontend | React 19, JavaScript, Vite 8 |
| Frontend checks | Oxlint |

## Repository layout

~~~text
restaurant-ordering/
├── src/
│   ├── main/java/com/restaurant/ordering/
│   │   ├── controller/       # REST endpoints
│   │   ├── dto/              # Request and response records
│   │   ├── entity/           # JPA entities and order status
│   │   ├── exception/        # Consistent API error responses
│   │   ├── repository/       # Spring Data repositories
│   │   └── service/          # Business logic
│   ├── main/resources/
│   │   └── application.properties
│   └── test/                 # Service unit tests
├── frontend/
│   ├── src/
│   │   ├── api/              # Shared fetch client
│   │   ├── customer/         # Customer kiosk screens
│   │   └── restaurant/       # Staff screens
│   ├── package.json
│   └── vite.config.js
├── .github/workflows/        # CI checks
├── pom.xml
└── README.md
~~~

## Run locally

### Prerequisites

- JDK 17
- Maven 3.6.3 or newer
- Node.js and npm versions compatible with the Vite version in frontend/package-lock.json

### 1. Start the backend

From the repository root, run:

~~~bash
mvn spring-boot:run
~~~

The Spring Boot API starts at http://localhost:8080.

### 2. Start the frontend

Open a second terminal:

~~~bash
cd frontend
npm ci
npm run dev
~~~

Vite prints the local frontend URL (normally http://localhost:5173).

- Customer kiosk: http://localhost:5173/
- Restaurant app: http://localhost:5173/restaurant

The frontend sends API requests to /api. During local development, frontend/vite.config.js proxies those requests to http://localhost:8080, so the backend should be running while using the frontend.

## Tests and frontend checks

Run backend tests from the repository root:

~~~bash
mvn test
~~~

Run frontend linting and a production build from the frontend directory:

~~~bash
npm run lint
npm run build
~~~

GitHub Actions runs the backend tests and frontend lint/build checks on pushes to main and pull requests targeting main.

## REST API overview

All endpoints are served by the Spring Boot backend on port 8080. Request and response bodies use JSON.

| Area | Method | Endpoint | Purpose |
|---|---|---|---|
| Categories | GET | /api/categories | List categories |
| Categories | POST | /api/categories | Create a category |
| Categories | PUT | /api/categories/{id} | Rename a category |
| Categories | DELETE | /api/categories/{id} | Delete an empty category (blocked while products belong to it) |
| Products | GET | /api/products | List products |
| Products | GET | /api/products?categoryId={id} | List products in a category |
| Products | POST | /api/products | Create a product |
| Products | PUT | /api/products/{id} | Update a product |
| Products | DELETE | /api/products/{id} | Delete a product |
| Products | PATCH | /api/products/{id}/availability | Change availability |
| Carts | POST | /api/carts | Create a cart |
| Carts | GET | /api/carts/{cartId} | Get a cart |
| Carts | POST | /api/carts/{cartId}/items | Add an item |
| Carts | PUT | /api/carts/{cartId}/items/{itemId} | Change item quantity |
| Carts | DELETE | /api/carts/{cartId}/items/{itemId} | Remove an item |
| Orders | POST | /api/carts/{cartId}/place-order | Place an order from a cart |
| Orders | GET | /api/orders | List orders |
| Orders | GET | /api/orders/{orderId} | Get order details |
| Orders | PATCH | /api/orders/{orderId}/status | Advance order status |

### Example request bodies

Create a category:

~~~json
{
  "name": "Beverages"
}
~~~

Create a product (the category must already exist):

~~~json
{
  "name": "Cold Coffee",
  "price": 120.00,
  "categoryId": 1,
  "imageUrl": null
}
~~~

Add a product to a cart:

~~~json
{
  "productId": 1,
  "quantity": 2
}
~~~

Place an order:

~~~json
{
  "customerMobileNumber": "9876543210"
}
~~~

Advance an order:

~~~json
{
  "status": "PREPARING"
}
~~~

The backend validates required fields and positive prices/quantities. Error responses use a consistent JSON shape containing status, error, and message.

## Local-development notes

- The application uses an H2 in-memory database configured in src/main/resources/application.properties. Data is temporary and is reset when the backend process restarts.
- The menu starts empty. Create categories and products in the Restaurant App before testing the customer kiosk.
- Product images are referenced by URL; the application does not upload or store image files.
- Authentication is not configured in this project. The restaurant-management endpoints are open, so run the application only in a trusted local development environment.
- This repository documents the local development setup; deployment configuration is not included.
