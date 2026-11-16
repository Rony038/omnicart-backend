# E-commerce Backend (Spring Boot 3 · Java 21 · PostgreSQL)

REST API for the storefront (Angular) and the admin dashboard (Angular).

## Run locally

1. Create the database:
   ```sql
   CREATE DATABASE ecommerce_db;
   ```
2. Check `src/main/resources/application.yml` (or set env vars `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`).
3. Start:
   ```bash
   mvn spring-boot:run
   ```
4. Open Swagger UI: http://localhost:8080/swagger-ui.html

Tables are created automatically (`ddl-auto: update`). On first start the app seeds:
- an admin user (`admin@example.com` / `Admin@12345`, override with `ADMIN_EMAIL` / `ADMIN_PASSWORD`) **change it immediately**
- all site settings, **blank** (logo, phones, email, address, social links) except delivery charges (60 / 120 / free-delivery off)
- empty "Privacy Policy" and "Return & Refund" pages
- an initial category tree (7 parents, ~35 children) editable from the admin dashboard

## Security model
| Path | Access |
|---|---|
| `/api/auth/**`, `/api/public/**`, `/uploads/**` | public |
| `/api/customer/**` | logged-in customer (Bearer JWT) |
| `/api/admin/**` | ROLE_ADMIN |

## API overview

**Auth** `POST /api/auth/register`, `POST /api/auth/login` (returns `{token, user}`; admin app checks `user.role`)

**Public (storefront)**
- `GET /api/public/categories` (tree), `/categories/featured`, `/categories/{slug}`, `/brands`
- `GET /api/public/products?category=&brandId=&q=&minPrice=&maxPrice=&inStock=&sort=&page=&size=`
  (`sort`: newest | price_asc | price_desc | popular | name; a parent category includes its subcategories)
- `GET /api/public/products/{slug}`, `/{slug}/related`, `/{slug}/reviews`
- `GET /api/public/products/best-offers | featured | top-selling | new-arrivals`
- `GET /api/public/banners?position=HERO|PROMO`, `/settings`, `/pages/{slug}`
- `POST /api/public/cart/validate`: re-prices a browser-held cart with current price and stock
- `POST /api/public/orders`: guest checkout (token optional, links the order to the customer if sent)
- `GET /api/public/orders/track?orderNumber=&phone=`, `GET /api/public/payment-methods`

**Customer** `/api/customer/profile`, `/password`, `/orders`, `/orders/{no}`, `/orders/{no}/cancel`, `/wishlist`, `POST /products/{id}/reviews`

**Admin** `/api/admin/` categories, brands, products (CRUD, `PATCH .../active`, `PATCH .../stock`), orders (list, detail, `PATCH /{id}/status`), customers, reviews (approve/delete), banners, pages, `settings`, `uploads`, `dashboard`

## Design notes
- **Images**: uploaded to `./uploads/<folder>/`, served at `/uploads/**`; stored URLs are relative (`/uploads/products/x.jpg`), so the frontends prefix the API base URL. `StorageService` is an interface; add an S3 implementation later and set `app.storage.type`.
- **Payments**: `PaymentGateway` interface + `CashOnDeliveryGateway`. To add bKash/Nagad/SSLCommerz, add a value to `PaymentMethod` and implement the interface; nothing else changes.
- **Delivery charge**: `delivery.inside_dhaka`, `delivery.outside_dhaka`, `delivery.free_threshold` in site settings.
- **Stock** is row-locked while an order is placed and restored on cancel/return. **Order status** flow is validated (e.g. DELIVERED only from SHIPPED).
- **Reviews** need admin approval before they are public and counted in ratings.
- Before production: replace `ddl-auto: update` with Flyway migrations, set a strong `JWT_SECRET`, restrict `CORS_ORIGINS`.
