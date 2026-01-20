## Minimal E‑Commerce Backend (Spring Boot + MongoDB)

This is a very simple e‑commerce backend built with Spring Boot and MongoDB.  
It is designed so that a beginner can read the code and understand the full flow:

- Products can be created and listed
- Users can add items to a cart
- Orders are created from the cart
- Payments are created using a mock payment flow
- A webhook endpoint updates the order status after “payment”

The code is intentionally straightforward: no security, no advanced patterns.

---

## Tech Stack

- Java 21
- Spring Boot 4 (web + data‑mongodb)
- MongoDB (running locally on `mongodb://localhost:27017`)

---

## Getting Started

### 1. Prerequisites

- Java 21 installed
- Maven installed
- MongoDB running locally (default port `27017`)

### 2. Run the application

In the project root:

```bash
mvn spring-boot:run
```

The app will start on:

- `http://localhost:8080`

Mongo DB name (set in `application.properties`):

- `ecommerce_db`

---

## Main Packages

- `model` – simple POJOs for:
  - `User`, `Product`, `CartItem`, `Order`, `OrderItem`, `Payment`
- `repository` – Spring Data MongoDB repositories
- `dto` – request bodies:
  - `AddToCartRequest`, `CreateOrderRequest`, `PaymentCreateRequest`, `PaymentWebhookRequest`
- `service` – business logic:
  - `ProductService`, `CartService`, `OrderService`, `PaymentService`
- `controller` – REST APIs:
  - `ProductController`, `CartController`, `OrderController`, `PaymentController`, `PaymentWebhookController`

---

## API Quick Reference (for Postman)

### 1. Product APIs

#### Create product  
`POST /api/products`

Body:

```json
{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

#### List products  
`GET /api/products`

---

### 2. Cart APIs

Use any string as `userId` (for example: `"user123"`).

#### Add to cart  
`POST /api/cart/add`

Body:

```json
{
  "userId": "user123",
  "productId": "PUT_PRODUCT_ID_HERE",
  "quantity": 2
}
```

#### Get user cart  
`GET /api/cart/user123`

Response (shape):

```json
[
  {
    "id": "cart123",
    "userId": "user123",
    "productId": "prod123",
    "quantity": 2,
    "product": {
      "id": "prod123",
      "name": "Laptop",
      "price": 50000.0
    }
  }
]
```

#### Clear cart  
`DELETE /api/cart/user123/clear`

---

### 3. Order APIs

#### Create order from cart  
`POST /api/orders`

Body:

```json
{
  "userId": "user123"
}
```

Response contains `id` (orderId) and `totalAmount`. Save that for the next steps.

#### Get order by id  
`GET /api/orders/{orderId}`

Response shape:

```json
{
  "id": "order123",
  "userId": "user123",
  "totalAmount": 100000.0,
  "status": "CREATED",
  "createdAt": "2026-01-20T10:00:00Z",
  "items": [ /* order items */ ],
  "payment": null
}
```

---

### 4. Payment + Webhook (Mock)

This is a simple mock payment flow, not a real gateway.

#### Create payment  
`POST /api/payments/create`

Body:

```json
{
  "orderId": "PUT_ORDER_ID_HERE",
  "amount": 100000.0
}
```

Response (simplified):

```json
{
  "id": "dbPaymentId",
  "orderId": "order123",
  "amount": 100000.0,
  "status": "PENDING",
  "paymentId": "pay_mock_...",
  "createdAt": "..."
}
```

#### Simulate webhook callback  
`POST /api/webhooks/payment`

Body:

```json
{
  "orderId": "PUT_ORDER_ID_HERE",
  "status": "SUCCESS"
}
```

This updates:

- `payment.status` → `SUCCESS`
- `order.status` → `PAID`

Now call:

`GET /api/orders/{orderId}`

You should see `status: "PAID"` and a `payment` object with `status: "SUCCESS"`.

---

## Typical Test Flow (Step‑by‑Step)

1. Create 2–3 products (`POST /api/products`).
2. Add items to cart for `user123` (`POST /api/cart/add`).
3. Check cart (`GET /api/cart/user123`).
4. Create order (`POST /api/orders` with `userId: "user123"`).
5. Create payment (`POST /api/payments/create` with that `orderId` and `amount`).
6. Simulate webhook (`POST /api/webhooks/payment` with `orderId` and `"status": "SUCCESS"`).
7. Get order (`GET /api/orders/{orderId}`) and confirm status is `PAID`.

This flow matches the in‑class assignment requirements.

