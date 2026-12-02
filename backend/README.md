# 🍏 FreshCart — Backend (Spring Boot API)

REST API for the Fruit Shop Management System, mapped to the **`fruit_shop`** MySQL
schema. Provides JWT auth with roles, OTP-ready registration, catalog (categories +
fruits + images + inventory), cart, wishlist, addresses, coupons, orders, payments
(Razorpay-ready), reviews, notifications, and dashboard analytics.

## Tech stack
- **Spring Boot 3.4.2** (Web, Data JPA, Security, Validation)
- **Java 21** bytecode target (runs on JDK 25)
- **MySQL** database `fruit_shop` (H2 available for a quick demo)
- **JWT** auth (jjwt 0.12.x) · currency **INR (₹)** · quantities in **kg**

## Prerequisites
- A JDK (17+; tested on JDK 25). Maven not required — use the bundled `./mvnw`.
- MySQL running locally (for the default profile).

## Configuration
| Variable      | Default     | Notes |
|---------------|-------------|-------|
| `DB_USERNAME` | `root`      | MySQL user |
| `DB_PASSWORD` | *(empty)*   | **Set to your MySQL password** |
| `JWT_SECRET`  | *(required)*| Secret used to sign JWTs |
| `MAIL_USERNAME` | *(empty)* | SMTP username |
| `MAIL_PASSWORD` | *(empty)* | SMTP app password |
| `RAZORPAY_KEY_ID` | *(empty)* | Razorpay key ID |
| `RAZORPAY_KEY_SECRET` | *(empty)* | Razorpay key secret |

Other toggles in `application.properties`: `app.otp.enabled` (default false — direct
registration; when true, OTP is logged + returned in dev), `app.razorpay.enabled`
(default false — mock checkout), `app.order.delivery-fee` / `free-delivery-threshold`.

## Run it

### Against MySQL (`fruit_shop`)
```bash
cd backend
DB_USERNAME=root DB_PASSWORD=your_mysql_password JWT_SECRET=replace-with-a-random-secret ./mvnw spring-boot:run
```
The DB/tables are created/updated automatically (`createDatabaseIfNotExist`, `ddl-auto=update`).

### Quick demo without MySQL (in-memory H2)
```bash
JWT_SECRET=replace-with-a-random-secret ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

API runs on **http://localhost:8080**.

## Seeded data (first run)
| Role  | Username   | Password   | Email |
|-------|------------|------------|-------|
| Admin | `admin`    | `admin123` | admin@fruitshop.com |
| User  | `customer` | `user123`  | user@fruitshop.com  |

Plus 5 categories, 12 fruits (with images), and 2 coupons (`FRESH10`, `WELCOME50`).

## API overview
- **Auth** (`/api/auth`): `register`, `verify-otp`, `login` (by username *or* email), `forgot-password`, `reset-password`
- **Catalog** (public GET): `/api/fruits` (`?categoryId=&search=&featured=&bestSeller=`), `/api/fruits/{id}`, `/api/fruits/{id}/reviews`, `/api/categories`
- **Customer**: `/api/cart`, `/api/wishlist`, `/api/addresses`, `/api/orders`, `/api/payments`, `/api/notifications`, `/api/user/profile`, `/api/user/dashboard`, `/api/coupons/validate`
- **Admin** (`/api/admin/**`, ROLE ADMIN): `fruits` (+`/stock`, `/inventory`), `categories`, `coupons`, `orders` (+`/status`), `users` (block / make-admin / delete), `payments`, `audit-logs`, `dashboard`

Auth rules: authenticated-but-unauthorized → **403**; unauthenticated → **401**.

## Notes
- The Spring Boot plugin passes `-Dnet.bytebuddy.experimental=true` so Hibernate works on JDK 25.
- OTP email & Razorpay capture are dev-mocked; wire real SMTP / Razorpay keys to enable.
